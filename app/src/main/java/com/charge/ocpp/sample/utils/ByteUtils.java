package com.charge.ocpp.sample.utils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ByteUtils {

    public static final byte[] EMPTY_BYTES = new byte[]{};

    public static final int BYTE_MAX = 0xff;

    public static byte[] getNonEmptyByte(byte[] bytes) {
        return bytes != null ? bytes : EMPTY_BYTES;
    }

    public static String byteToString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();

        if (!isEmpty(bytes)) {
            for (int i = 0; i < bytes.length; i++) {
                sb.append(String.format("%02X", bytes[i]));
            }
        }
        return sb.toString().toUpperCase().trim();
    }

    public static String byteToStringWithSpace(byte[] bytes) {
        StringBuilder sb = new StringBuilder();

        if (!isEmpty(bytes)) {
            for (int i = 0; i < bytes.length; i++) {
                sb.append(String.format("%02X", bytes[i]));
                sb.append(" ");
            }
        }
        return sb.toString().toUpperCase().trim();
    }

    public static String ByteToString(byte[] bytes) {
        StringBuilder strBuilder = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] != 0) {
                strBuilder.append((char) bytes[i]);
            }
        }
        return strBuilder.toString();
    }

    public static String ByteToString(byte[] bytes, boolean rightPaddingZero) {
        StringBuilder strBuilder = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] != 0) {
                strBuilder.append((char) bytes[i]);
            } else {
                if (rightPaddingZero) {
                    strBuilder.append("0");
                }
            }
        }
        return strBuilder.toString();
    }

    public static byte[] trimLast(byte[] bytes) {
        int i = bytes.length - 1;
        for (; i >= 0; i--) {
            if (bytes[i] != 0) {
                break;
            }
        }
        return Arrays.copyOfRange(bytes, 0, i + 1);
    }

    public static byte[] hexToByte(String hex) {
        int m = 0, n = 0;
        int byteLen = hex.length() / 2; // 每两个字符描述一个字节
        byte[] ret = new byte[byteLen];
        for (int i = 0; i < byteLen; i++) {
            m = i * 2 + 1;
            n = m + 1;
            int intVal = Integer.decode("0x" + hex.substring(i * 2, m) + hex.substring(m, n));
            ret[i] = Byte.valueOf((byte) intVal);
        }
        return ret;
    }

    public static byte[] stringToBytes(String hexString) {
        if (hexString == null || hexString.equals("") || hexString.length() % 2 != 0) {
            return null;
        }

        int length = hexString.length() / 2;
        char[] hexChars = hexString.toUpperCase().toCharArray();
        byte[] bytes = new byte[length];
        String hexDigits = "0123456789ABCDEF";
        for (int i = 0; i < length; i++) {
            int pos = i * 2; // 两个字符对应一个byte
            int h = hexDigits.indexOf(hexChars[pos]) << 4; // 注1
            int l = hexDigits.indexOf(hexChars[pos + 1]); // 注2
            if (h == -1 || l == -1) { // 非16进制字符
                return null;
            }
            bytes[i] = (byte) (h | l);
        }
        return bytes;
    }

    public static void hexStringToBytes(byte[] dst, int position, String hexString, int len) {
        if (StringUtils.isBlank(hexString)) {
            return;
        }
        hexString = hexString.toUpperCase();
        char[] hexChars = hexString.toCharArray();
        int index = 0;
        for (int i = len - 1; i >= 0; i--) {
            int pos = i * 2;
            dst[index + position] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
            index++;
        }
    }


    public static byte[] validationByte(byte[] src) {
        List<Byte> bytes = new ArrayList<>();
        for (byte b : src) {
            if (b != 0) {
                bytes.add(b);
            }
        }
        byte[] dest = new byte[bytes.size()];
        for (int i = 0; i < bytes.size(); i++) {
            dest[i] = bytes.get(i);
        }
        return dest;
    }

    private static byte charToByte(char c) {
        int a = "0123456789ABCDEF".indexOf(c);
        return (byte) a;
    }


    /**
     * @param dst
     * @param pos
     * @param value
     * @param len
     */
    public static void fillBytes(byte[] dst, int pos, int value, int len) {
        for (int i = 0; i < len; i++) {
            dst[pos + i] = (byte) (value & 0xff);
            value = (value >> 8);
        }
    }

    /**
     * fill bytes, in little endian
     *
     * @param dst
     * @param pos
     * @param value
     */
    public static void fillBytes(byte[] dst, int pos, String value) {
        for (int i = 0; i < value.length(); i++) {
            dst[pos + i] = (byte) (value.charAt(i) & 0xff);
        }
    }

    public static void fillBytes(byte[] dst, int pos, byte[] data) {
        if (data.length == 0) {
            return;
        }
        for (int i = 0; i < data.length; i++) {
            dst[pos + i] = data[i];
        }
    }

    public static int byte2Int(byte b) {
        //Java 总是把 byte 当做有符处理；我们可以通过将其和 0xFF 进行二进制与得到它的无符值
        return b & 0xFF;
    }

    /**
     * 字符串两两转byte
     *
     * @param hexString
     * @return
     */
    public static byte[] hexStringToByteArray(String hexString) {
        if (hexString.length() % 2 != 0) {
            throw new IllegalArgumentException("输入的十六进制字符串的长度必须是偶数");
        }
        byte[] result = new byte[hexString.length() / 2];
        for (int i = 0; i < hexString.length(); i += 2) {
            int index = i / 2;
            result[index] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4)
                    + Character.digit(hexString.charAt(i + 1), 16));
        }
        return result;
    }

    /**
     * 字节数组转为String，每个字节用2个字符表示
     *
     * @param bytes
     * @return
     */
    public static String byteArrayToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            // 将每个字节转换为无符号整数，并转换为十六进制字符串
            String hex = Integer.toHexString(b & 0xFF).toUpperCase();
            // 如果十六进制字符串长度为1，前面补0
            if (hex.length() == 1) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }

    /**
     * 4位字节数组转换为整型 低字节在前
     *
     * @param
     * @return
     */
    public static int byte2Int(byte[] b) {
        if (b == null) {
            return 0;
        }
        int length = b.length;
        int intValue = 0;
        for (int i = 0; i < length; i++) {
            int shift = i * 8;
            intValue += (b[i] & 0xFF) << shift;
        }
        return intValue;
    }

    public static short byte2Short(byte[] byteArray) {
//        if (byteArray.length < 2) {
//            return 0;
//        }
//
//        int byte1 = byteArray[0] & 0xFF;
//        int byte2 = byteArray[1] & 0xFF;
//        return (short) ((byte1 << 8) | byte2);
        return byte2Short(byteArray, true);
    }

    /**
     * 字节转整型
     * 1个字节，2个字节，4个字节 转 Int
     */
    public static int byte2IntAuto(byte[] byteArray) {
        if (byteArray == null) {
            return 0;
        }

        // 若字节长度为2
        if (byteArray.length == 2) {
            return byte2Short(byteArray, true);
        }
        return byte2Int(byteArray);
    }

    /**
     * 字节转short
     *
     * @param isLittleEndian true:小端 , false:大端
     */
    public static short byte2Short(byte[] byteArray, boolean isLittleEndian) {
        if (byteArray.length < 2) {
            return 0;
        }

        int byte1 = byteArray[0] & 0xFF;
        int byte2 = byteArray[1] & 0xFF;
        if (isLittleEndian) {
            return (short) ((byte2 << 8) | byte1);
        } else {
            return (short) ((byte1 << 8) | byte2);
        }
    }

    public static boolean isEmpty(byte[] bytes) {
        return bytes == null || bytes.length == 0;
    }

    public static byte[] fromInt(int n) {
        byte[] bytes = new byte[4];
        for (int i = 0; i < 4; i++) {
            bytes[i] = (byte) (n >>> (i * 8));
        }

        return bytes;
    }

    public static byte[] fromInt(int n, int len) {
        byte[] bytes = new byte[len];
        for (int i = 0; i < len; i++) {
            bytes[i] = (byte) (n >>> (i * 8));
        }
        return bytes;
    }

    public static boolean byteEquals(byte[] lbytes, byte[] rbytes) {
        if (lbytes == null && rbytes == null) {
            return true;
        }

        if (lbytes == null || rbytes == null) {
            return false;
        }

        int llen = lbytes.length;
        int rlen = rbytes.length;

        if (llen != rlen) {
            return false;
        }

        for (int i = 0; i < llen; i++) {
            if (lbytes[i] != rbytes[i]) {
                return false;
            }
        }

        return true;
    }

    public static byte[] fillBeforeBytes(byte[] bytes, int len, byte fill) {

        byte[] result = bytes;
        int oldLen = (bytes != null ? bytes.length : 0);

        if (oldLen < len) {
            result = new byte[len];

            for (int i = len - 1, j = oldLen - 1; i >= 0; i--, j--) {
                if (j >= 0) {
                    result[i] = bytes[j];
                } else {
                    result[i] = fill;
                }
            }
        }

        return result;
    }

    public static byte[] cutBeforeBytes(byte[] bytes, byte cut) {
        if (ByteUtils.isEmpty(bytes)) {
            return bytes;
        }

        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] != cut) {
                return Arrays.copyOfRange(bytes, i, bytes.length);
            }
        }

        return EMPTY_BYTES;
    }

    public static byte[] cutAfterBytes(byte[] bytes, byte cut) {
        if (ByteUtils.isEmpty(bytes)) {
            return bytes;
        }

        for (int i = bytes.length - 1; i >= 0; i--) {
            if (bytes[i] != cut) {
                return Arrays.copyOfRange(bytes, 0, i + 1);
            }
        }

        return EMPTY_BYTES;
    }

    public static byte[] getBytes(byte[] bytes, int start, int end) {
        if (bytes == null) {
            return null;
        }

        if (start < 0 || start >= bytes.length) {
            return null;
        }

        if (end < 0 || end >= bytes.length) {
            return null;
        }

        if (start > end) {
            return null;
        }

        byte[] newBytes = new byte[end - start + 1];

        for (int i = start; i <= end; i++) {
            newBytes[i - start] = bytes[i];
        }

        return newBytes;
    }

    public static int ubyteToInt(byte b) {
        return (int) b & 0xFF;
    }

    public static boolean isAllFF(byte[] bytes) {
        int len = (bytes != null ? bytes.length : 0);

        for (int i = 0; i < len; i++) {
            if (ubyteToInt(bytes[i]) != BYTE_MAX) {
                return false;
            }
        }

        return true;
    }

    public static byte[] fromLong(long n) {
        byte[] bytes = new byte[8];

        for (int i = 0; i < 8; i++) {
            bytes[i] = (byte) (n >>> (i * 8));
        }

        return bytes;
    }

    public static void copy(byte[] lbytes, byte[] rbytes, int lstart, int rstart) {
        if (lbytes != null && rbytes != null && lstart >= 0) {
            for (int i = lstart, j = rstart; j < rbytes.length && i < lbytes.length; i++, j++) {
                lbytes[i] = rbytes[j];
            }
        }
    }

    public static boolean equals(byte[] array1, byte[] array2) {
        return equals(array1, array2, Math.min(array1.length, array2.length));
    }

    public static boolean equals(byte[] array1, byte[] array2, int len) {
        if (array1 == array2) {
            return true;
        }
        if (array1 == null || array2 == null || array1.length < len || array2.length < len) {
            return false;
        }
        for (int i = 0; i < len; i++) {
            if (array1[i] != array2[i]) {
                return false;
            }
        }
        return true;
    }

    public static byte[] get(byte[] bytes, int offset) {
        return get(bytes, offset, bytes.length - offset);
    }

    public static byte[] get(byte[] bytes, int offset, int len) {
        byte[] result = new byte[len];
        System.arraycopy(bytes, offset, result, 0, len);
        return result;
    }

    public static byte[] fromShort(short n) {
        return new byte[]{
                (byte) n, (byte) (n >>> 8)
        };
    }


    public static byte[] longToBytes(long values) {
        byte[] buffer = new byte[8];
        for (int i = 0; i < 8; i++) {
            int offset = 64 - (i + 1) * 8;
            buffer[i] = (byte) ((values >> offset) & 0xff);
        }
        return buffer;
    }


    public static String byteToBit(byte b) {
        StringBuilder sb = new StringBuilder();
        sb.append((byte) ((b >> 7) & 0x1));
        sb.append((byte) ((b >> 6) & 0x1));
        sb.append((byte) ((b >> 5) & 0x1));
        sb.append((byte) ((b >> 4) & 0x1));
        sb.append((byte) ((b >> 3) & 0x1));
        sb.append((byte) ((b >> 2) & 0x1));
        sb.append((byte) ((b >> 1) & 0x1));
        sb.append((byte) ((b >> 0) & 0x1));
        return sb.toString();
    }

    /**
     * 低字节在前高字节在后
     *
     * @param bytes
     * @return
     */
    public static String bytesToBit(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        int length = bytes.length;
        for (int i = length - 1; i >= 0; i--) {
            byte b = bytes[i];
            for (int j = 7; j >= 0; j--) {
                sb.append((byte) ((b >> j) & 0x1));
            }
        }
        return sb.toString();
    }


    public static String intToBitStr(int source) {
        int[] arr = {0, 0, 0, 0, 0, 0, 0, 0};
        String bitStr = Integer.toBinaryString(source);
        int bitStrLen = bitStr.length();
        int offset = arr.length - bitStrLen;
        for (int i = 0; i < bitStrLen; i++) {
            arr[offset + i] = Integer.valueOf(bitStr.substring(i, i + 1));
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
        }
        return sb.toString();
    }

    public static int binaryToDecimal(String binarySource) {
        return (new BigInteger(binarySource, 2)).intValue();
    }

    /**
     * check sum 校验
     *
     * @param p
     * @return
     */
    public static byte checksum(byte[] p) {
        byte checksumValue = 0;
        if (p == null) {
            return 0x00;
        }
        for (int iCheck = 0; iCheck < p.length; iCheck++) {
            if (iCheck == 7) {
                continue;
            } else {
                checksumValue = (byte) (checksumValue ^ p[iCheck]);
            }
        }
        return checksumValue;
    }


    /**
     * 方法1：使用位运算获取第n位（0索引，从最低位开始）
     * 注意：n通常从0开始，0表示最低位（最右边）
     */
    public static int getBitByBitwise(int num, int n) {
        if (n < 0 || n >= 32) {  // int 是32位
            throw new IllegalArgumentException("n必须在0-31范围内");
        }
        // 将目标位移到最低位，然后与1进行与运算
        return (num >> n) & 1;
    }

    /**
     * 设置第n位为1
     * @param num 原始数字
     * @param n 位位置（0-31，0表示最低位）
     * @return 修改后的数字
     */
    public static int setBitToOne(int num, int n) {
        if (n < 0 || n >= 32) {
            throw new IllegalArgumentException("n必须在0-31范围内");
        }

        // 使用位或运算设置位
        return num | (1 << n);
    }

    /**
     * 设置第n位为0
     */
    public static int setBitToZero(int num, int n) {
        if (n < 0 || n >= 32) {
            throw new IllegalArgumentException("n必须在0-31范围内");
        }

        // 创建掩码：除了第n位为0，其他位都为1
        int mask = ~(1 << n);
        return num & mask;
    }

    /**
     * 切换第n位的值（0变1，1变0）
     */
    public static int toggleBit(int num, int n) {
        if (n < 0 || n >= 32) {
            throw new IllegalArgumentException("n必须在0-31范围内");
        }

        // 使用异或运算切换位
        return num ^ (1 << n);
    }
}
