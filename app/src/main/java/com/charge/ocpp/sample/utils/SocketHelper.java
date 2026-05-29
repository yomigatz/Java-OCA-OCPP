package com.charge.ocpp.sample.utils;

import android.util.Pair;

import com.charge.ocpp.sample.socket.Constants;
import com.charge.ocpp.sample.socket.SocketCMD;
import com.charge.ocpp.sample.socket.SocketConnectListener;
import com.neovisionaries.ws.client.WebSocket;
import com.neovisionaries.ws.client.WebSocketAdapter;
import com.neovisionaries.ws.client.WebSocketCloseCode;
import com.neovisionaries.ws.client.WebSocketException;
import com.neovisionaries.ws.client.WebSocketFactory;
import com.neovisionaries.ws.client.WebSocketFrame;
import com.neovisionaries.ws.client.WebSocketState;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

public class SocketHelper {

    private static final String TAG = SocketHelper.class.getSimpleName();

    private volatile static SocketHelper sInstance;

    private WebSocket ws;

    private WebSocketFactory wsFactory;


    // 心跳间隔
    private static final long HEARTBEAT_INTERVAL = 30 * 1000L;

    // Socket连接监听
    private SocketConnectListener mSocketConnectListener;

    private SocketHelper() {
        wsFactory = new WebSocketFactory();
        wsFactory.setConnectionTimeout(30 * 1000);
    }

    public static SocketHelper getInstance() {
        if (sInstance == null) {
            synchronized (SocketHelper.class) {
                if (sInstance == null) {
                    sInstance = new SocketHelper();
                }
            }
        }
        return sInstance;
    }

    // 心跳数据线程
    private final Runnable runnableHeartbeatSender = new Runnable() {
        @Override
        public void run() {
            try {
                if (ws != null && ws.getState() == WebSocketState.OPEN) {
                    JSONArray jsonArray = generateSendCommunicationData(SocketCMD.HEARTBEAT);
                    ws.sendText(jsonArray.toString());
                    BluetoothContext.postDelayed(this, HEARTBEAT_INTERVAL);
                } else {
                }
            } catch (Exception ignored) {
            }
        }
    };

    // 超时监听
    private Runnable runnableDisconnect = new Runnable() {
        @Override
        public void run() {
            disconnectSocket(ws);
        }
    };

    /**
     * 连接Socket
     *
     * @param wsUrl
     * @param token
     * @param appKind
     */
    public void connect(String wsUrl, String token, String appKind, SocketConnectListener listener) {
        this.mSocketConnectListener = listener;
        try {
            ws = wsFactory.createSocket(wsUrl);
            ws.addHeader("Authorization", token);
            ws.addHeader("EVC-AppKind", appKind);
            ws.addListener(webSocketAdapter);
            ws.connectAsynchronously();
        } catch (Exception e) {
            Logg.e(e.toString());
            e.printStackTrace();
        }
    }

    private final WebSocketAdapter webSocketAdapter = new WebSocketAdapter() {
        @Override
        public void onConnected(WebSocket websocket, Map<String, List<String>> headers) throws Exception {
            Logg.v("WebSocket: onConnected: headers=" + headers);
//            BluetoothContext.postDelayed(runnableDisconnect, 10000);
        }

        @Override
        public void onDisconnected(WebSocket websocket, WebSocketFrame serverCloseFrame, WebSocketFrame clientCloseFrame, boolean closedByServer) throws Exception {
            super.onDisconnected(websocket, serverCloseFrame, clientCloseFrame, closedByServer);
            Logg.v("WebSocket: onDisconnected: closedByServer=" + closedByServer);
        }

        @Override
        public void onConnectError(WebSocket websocket, WebSocketException exception) throws Exception {
            Logg.v("WebSocket: onConnectError: exception=" + exception);
            // Socket连接失败，连接失败
            if (mSocketConnectListener != null) mSocketConnectListener.onDisconnected();
        }

        @Override
        public void onError(WebSocket websocket, WebSocketException cause) throws Exception {
            super.onError(websocket, cause);
            Logg.v("WebSocket: onError: cause=" + cause);
        }

        @Override
        public void onStateChanged(WebSocket websocket, WebSocketState newState) throws Exception {
            Logg.v("WebSocket: onStateChanged: newState=" + newState);
            if (newState == WebSocketState.OPEN) {
                mSocketConnectListener.onConnected();
                BluetoothContext.removeCallbacks(runnableDisconnect);
                BluetoothContext.postDelayed(runnableHeartbeatSender, HEARTBEAT_INTERVAL);
            } else if (newState == WebSocketState.CLOSED) {
                mSocketConnectListener.onDisconnected();
                BluetoothContext.removeCallbacks(runnableDisconnect);
//                BluetoothContext.removeCallbacks(runnableHeartbeatSender);
            }
//            mStateListener.onStateChanged(websocket, newState);
        }

        @Override
        public void onTextMessage(WebSocket websocket, String text) throws Exception {
            Logg.v("WebSocket: onTextMessage: text=" + text);
            JSONArray jsonArray = new JSONArray(text);
            if (jsonArray.length() < 4) {
                // 数据格式不支持
                Logg.v("WebSocket: onTextMessage: The format is not supported.");
                return;
            }
            // 通讯方向，2 请求、3 响应、4 数据解析失败
            int communicationDirection = jsonArray.optInt(0, -1);
            if (communicationDirection == -1) {
                // 数据格式不支持
                Logg.v("WebSocket: onTextMessage: communicationDirection = -1.");
                return;
            }
            // 通信编号
            String sequenceNumber = jsonArray.optString(1, "");
            // 通信指令类型
            String cmdType = jsonArray.optString(2, "");
            if (sequenceNumber.isEmpty()) {
                Logg.v("WebSocket: onTextMessage: sequenceNumber is null.");
                return;
            }
            if (cmdType.isEmpty()) {
                // 数据格式不支持
                Logg.v("WebSocket: onTextMessage: cmdType is null.");
                return;
            }
            // 分发处理数据
            handleTextMessage(websocket, communicationDirection, sequenceNumber, cmdType, jsonArray);
        }

        @Override
        public void onFrameSent(WebSocket websocket, WebSocketFrame frame) throws Exception {
            Logg.v("WebSocket: onFrameSent: frame=" + frame);
        }

        @Override
        public void onSendError(WebSocket websocket, WebSocketException cause, WebSocketFrame frame) throws Exception {
            Logg.v("WebSocket: onSendError: cause=" + cause);
        }
    };


    /**
     * 处理消息
     */
    private void handleTextMessage(WebSocket websocket, int communicationDirection, String sequenceNumber, String cmdType, JSONArray jsonArray) {
        JSONObject jsonData = jsonArray.optJSONObject(3);
        switch (cmdType) {
            case SocketCMD.HEARTBEAT:
                // 心跳指令
                break;
            case SocketCMD.CONNECTION_STATUS:
                // 连接状态通知
                // 移除超时Socket超时响应
                BluetoothContext.removeCallbacks(runnableDisconnect);
                // Socket连接状态响应
                int connectionStatus = jsonData.optInt("status", -1);
                // Socket连接状态校验
                if (connectionStatus != 1) {
                    // 拒绝Socket连接
                    disconnectSocket(websocket);
                } else {
                    // 允许连接结束
                    if (mSocketConnectListener != null) {
                        mSocketConnectListener.onConnected();
                    }
                }
                break;
            case SocketCMD.REMOTE_CONFIGURATION:
                // 远程DataTransfer透传响应
//                if (mRemoteConfigurationListener != null) {
//                    mRemoteConfigurationListener.onRemoteData(websocket, cmdType, jsonData);
//                }
                break;
            default:
                // 通信数据json对象
//                ITextMessage strategy = mStrategies.get(cmdType);
//                if (strategy != null) {
//                    strategy.onTextMessage(websocket, communicationDirection, sequenceNumber, cmdType, jsonData, mNotificationListener, mRemoteOcppListener);
//                }
                break;
        }
    }

    /**
     * 处理异常数据
     * <p>
     *
     * @param type           通讯方向，2 请求、3 响应、4 数据解析失败
     * @param sequenceNumber 通信编号
     * @param cmdType        通信指令类型
     * @param errMsg         异常信息
     */
    private void processingErrorData(WebSocket websocket, int type, String sequenceNumber, String cmdType, String errMsg) {
        Logg.e("processingErrorData -> [type]: " + type + " , [sequenceNumber]: " + sequenceNumber);
        Logg.e("processingErrorData -> [cmdType]: " + cmdType + ", [errMsg]:" + errMsg);
    }

    private JSONArray generateSendCommunicationData(String remoteCmdType, String deviceNumber, byte[] value) throws JSONException {
        JSONArray result = new JSONArray();
        // 2 请求、3 响应、4 数据解析失败
        result.put(2);
        result.put(StringUtils.generateCommunicationNumber());
        result.put(remoteCmdType);
        // 通讯数据
        JSONObject dataJson = new JSONObject();
        switch (remoteCmdType) {
            case SocketCMD.REMOTE_CONFIGURATION:
                // 请求时间，utc格式
                dataJson.put("timestamp", StringUtils.currentUtcString());
                // 发送蓝牙指令类型
                String cmd = String.format("%02X", value[1]);
                dataJson.put("instructType", cmd);
                // 发送原始数据
                dataJson.put("originalData", ByteUtils.byteToString(value));
                // 设备号
                dataJson.put("deviceNumber", deviceNumber);
                break;
            case SocketCMD.HEARTBEAT:
                // 心跳数据
                break;
            default:
                break;
        }
        result.put(dataJson);
        return result;
    }

    /**
     * 生成通用的数据包
     *
     * @param communicationDirection 通讯反向
     * @param sequenceNumber         通信编号
     * @param remoteCmdType          通信指令类型
     * @param jsonObject             通信数据
     */
    private JSONArray generateSendCommonData(int communicationDirection, String sequenceNumber, String remoteCmdType, JSONObject jsonObject) {
        JSONArray result = new JSONArray();
        // 2 请求、3 响应、4 数据解析失败
        result.put(communicationDirection);
        result.put(sequenceNumber);
        result.put(remoteCmdType);
        // 通讯数据
        if (jsonObject != null) {
            result.put(jsonObject);
        }
        return result;
    }

    private JSONArray generateSendCommunicationData(String remoteCmdType) throws JSONException {
        return generateSendCommunicationData(remoteCmdType, null, null);
    }

    private void disconnectSocket(WebSocket webSocket) {
        if (webSocket != null) {
            webSocket.disconnect(WebSocketCloseCode.NORMAL, null, 0L);
        }
    }

    public void disconnectSocket() {
        disconnectSocket(ws);
    }

    // 判断Socket是否连接上
    public boolean isConnectStatus() {
        if (ws == null) return false;
        return ws.getState() == WebSocketState.OPEN;
    }

    public int getConnectStatus() {
        if (ws == null) return Constants.STATUS_DISCONNECTED;
        return ws.getState() == WebSocketState.OPEN ? Constants.STATUS_CONNECTED : Constants.STATUS_DISCONNECTED;
    }

    /**
     * 发送通用的回复
     *
     * @param sequenceNumber 通信编号
     * @param remoteCmdType  通信指令类型
     * @param status         1 接收、2 拒绝
     * @return 返回发送结果
     */
    public boolean sendText(String sequenceNumber, String remoteCmdType, int status) {
        try {
            // 通讯数据json对象
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("status", status);
            // 构建数据格式
            JSONArray jsonArray = generateSendCommonData(3, remoteCmdType, sequenceNumber, jsonObject);
            boolean result = sendText(jsonArray.toString());
            Logg.v("WebSocket: sendText: result=" + result + " jsonArray=" + jsonArray);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Logg.e("WebSocket: sendText: e=" + e.getMessage());
            return false;
        }
    }


    /**
     * 发送消息
     *
     * @param communicationDirection 通讯反向
     * @param sequenceNumber         通信编号
     * @param remoteCmdType          通信指令类型
     * @param jsonObject             通信数据
     * @return 返回发送成功失败的结果
     */
    public Pair<Boolean, JSONArray> sendText(int communicationDirection, String sequenceNumber, String remoteCmdType, JSONObject jsonObject) {
        JSONArray jsonArray = generateSendCommonData(communicationDirection, sequenceNumber, remoteCmdType, jsonObject);
        boolean result = sendText(jsonArray.toString());
        Logg.v("WebSocket: sendText: result=" + result + " jsonArray=" + jsonArray);
        return new Pair<>(result, jsonArray);
    }

    /**
     * 发送消息
     *
     * @param communicationDirection 通讯方向
     * @param remoteCmdType          通信指令类型
     * @param jsonObject             通信数据
     * @return 返回发送成功失败的结果
     */
    public Pair<Boolean, JSONArray> sendText(int communicationDirection, String remoteCmdType, JSONObject jsonObject) {
        return sendText(communicationDirection, StringUtils.generateCommunicationNumber(), remoteCmdType, jsonObject);
    }

    /**
     * 发送数据
     *
     * @param remoteCmdType 远程指令
     * @param deviceNumber  设备号
     * @param value         原始数据
     * @return 返回响应结果
     */
    public boolean sendText(String remoteCmdType, String deviceNumber, byte[] value) {
        try {
            JSONArray jsonArray = generateSendCommunicationData(remoteCmdType, deviceNumber, value);
            boolean result = sendText(jsonArray.toString());
            Logg.v("WebSocket: sendText: result=" + result + " jsonArray=" + jsonArray);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 发送数据包
     *
     * @param data 数据包内容
     */
    public boolean sendText(String data) {
        if (ws == null) return false;
        ws.sendText(data);
        return true;
    }
}
