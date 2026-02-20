package com.curissystem.curishmi.modbus

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.OutputStream
import java.net.Socket
import java.net.SocketTimeoutException

private const val TAG = "ModbusClient"

/**
 * Kotlin port of EasyModbus ModbusClient (TCP mode only).
 * Supports Read/Write Coils and Holding Registers (Function Codes 1, 3, 5, 6, 15, 16).
 */
class ModbusClient(
    private val ipAddress: String,
    private val port: Int = 502,
    private val connectTimeoutMs: Int = 1000,
    private val unitId: Byte = 0x01
) {
    var numberOfRetries: Int = 3
    var isConnected: Boolean = false
        private set

    private var socket: Socket? = null
    private var inputStream: DataInputStream? = null
    private var outputStream: OutputStream? = null
    private var transactionId: Int = 0

    suspend fun connect(): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val s = Socket()
            s.connect(java.net.InetSocketAddress(ipAddress, port), connectTimeoutMs)
            s.soTimeout = 5000
            socket = s
            inputStream = DataInputStream(s.getInputStream())
            outputStream = s.getOutputStream()
            isConnected = true
            Log.d(TAG, "Connected to $ipAddress:$port")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Connect failed: ${e.message}")
            isConnected = false
            false
        }
    }

    fun disconnect() {
        try {
            socket?.close()
        } catch (_: Exception) {}
        socket = null
        inputStream = null
        outputStream = null
        isConnected = false
    }

    suspend fun readCoils(startAddress: Int, count: Int): BooleanArray? =
        withContext(Dispatchers.IO) { readBooleans(0x01, startAddress, count) }

    suspend fun readDiscreteInputs(startAddress: Int, count: Int): BooleanArray? =
        withContext(Dispatchers.IO) { readBooleans(0x02, startAddress, count) }

    suspend fun readHoldingRegisters(startAddress: Int, count: Int): IntArray? =
        withContext(Dispatchers.IO) { readRegisters(0x03, startAddress, count) }

    suspend fun readInputRegisters(startAddress: Int, count: Int): IntArray? =
        withContext(Dispatchers.IO) { readRegisters(0x04, startAddress, count) }

    suspend fun writeSingleCoil(address: Int, value: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            val outValue = if (value) 0xFF00 else 0x0000
            val pdu = byteArrayOf(
                0x05,
                (address shr 8).toByte(), address.toByte(),
                (outValue shr 8).toByte(), outValue.toByte()
            )
            val resp = sendRequest(pdu) ?: return@withContext false
            resp.size >= 6
        }

    suspend fun writeSingleRegister(address: Int, value: Int): Boolean =
        withContext(Dispatchers.IO) {
            val pdu = byteArrayOf(
                0x06,
                (address shr 8).toByte(), address.toByte(),
                (value shr 8).toByte(), value.toByte()
            )
            val resp = sendRequest(pdu) ?: return@withContext false
            resp.size >= 6
        }

    suspend fun writeMultipleCoils(startAddress: Int, values: BooleanArray): Boolean =
        withContext(Dispatchers.IO) {
            val byteCount = (values.size + 7) / 8
            val coilBytes = ByteArray(byteCount)
            values.forEachIndexed { i, v -> if (v) coilBytes[i / 8] = (coilBytes[i / 8].toInt() or (1 shl (i % 8))).toByte() }
            val pdu = ByteArray(6 + byteCount).apply {
                this[0] = 0x0F
                this[1] = (startAddress shr 8).toByte(); this[2] = startAddress.toByte()
                this[3] = (values.size shr 8).toByte(); this[4] = values.size.toByte()
                this[5] = byteCount.toByte()
                coilBytes.copyInto(this, 6)
            }
            val resp = sendRequest(pdu) ?: return@withContext false
            resp.size >= 6
        }

    suspend fun writeMultipleRegisters(startAddress: Int, values: IntArray): Boolean =
        withContext(Dispatchers.IO) {
            val byteCount = values.size * 2
            val pdu = ByteArray(6 + byteCount).apply {
                this[0] = 0x10
                this[1] = (startAddress shr 8).toByte(); this[2] = startAddress.toByte()
                this[3] = (values.size shr 8).toByte(); this[4] = values.size.toByte()
                this[5] = byteCount.toByte()
                values.forEachIndexed { i, v ->
                    this[6 + i * 2] = (v shr 8).toByte()
                    this[7 + i * 2] = v.toByte()
                }
            }
            val resp = sendRequest(pdu) ?: return@withContext false
            resp.size >= 6
        }

    private fun readBooleans(fc: Int, startAddress: Int, count: Int): BooleanArray? {
        val pdu = byteArrayOf(
            fc.toByte(),
            (startAddress shr 8).toByte(), startAddress.toByte(),
            (count shr 8).toByte(), count.toByte()
        )
        val resp = sendRequest(pdu) ?: return null
        val result = BooleanArray(count)
        for (i in 0 until count) {
            result[i] = (resp[2 + i / 8].toInt() and (1 shl (i % 8))) != 0
        }
        return result
    }

    private fun readRegisters(fc: Int, startAddress: Int, count: Int): IntArray? {
        val pdu = byteArrayOf(
            fc.toByte(),
            (startAddress shr 8).toByte(), startAddress.toByte(),
            (count shr 8).toByte(), count.toByte()
        )
        val resp = sendRequest(pdu) ?: return null
        val result = IntArray(count)
        for (i in 0 until count) {
            result[i] = ((resp[2 + i * 2].toInt() and 0xFF) shl 8) or (resp[3 + i * 2].toInt() and 0xFF)
        }
        return result
    }

    private fun sendRequest(pdu: ByteArray): ByteArray? {
        repeat(numberOfRetries) { attempt ->
            try {
                if (!isConnected) return null
                val tid = ++transactionId
                val mbap = ByteArray(6 + pdu.size).apply {
                    this[0] = (tid shr 8).toByte(); this[1] = tid.toByte()
                    this[2] = 0; this[3] = 0
                    val len = pdu.size + 1
                    this[4] = (len shr 8).toByte(); this[5] = len.toByte()
                    this[6] = unitId
                    pdu.copyInto(this, 7)
                }
                outputStream?.write(mbap)
                outputStream?.flush()

                val header = ByteArray(7)
                inputStream?.readFully(header)
                val respLen = ((header[4].toInt() and 0xFF) shl 8) or (header[5].toInt() and 0xFF) - 1
                val body = ByteArray(respLen)
                inputStream?.readFully(body)

                if ((body[0].toInt() and 0x80) != 0) {
                    Log.w(TAG, "Modbus exception code: ${body[1]}")
                    return null
                }
                return body
            } catch (e: SocketTimeoutException) {
                Log.w(TAG, "Timeout on attempt ${attempt + 1}")
            } catch (e: Exception) {
                Log.e(TAG, "Modbus error on attempt ${attempt + 1}: ${e.message}")
                isConnected = false
                return null
            }
        }
        return null
    }
}
