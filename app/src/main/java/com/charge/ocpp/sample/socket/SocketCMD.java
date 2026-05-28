package com.charge.ocpp.sample.socket;

public final class SocketCMD {
    /**
     * 远程指令
     */
    public static final String REMOTE_CONFIGURATION = "RemoteConfiguration";
    /**
     * 心跳指令
     */
    public static final String HEARTBEAT = "Heartbeat";
    /**
     * 连接状态
     */
    public static final String CONNECTION_STATUS = "ConnectionStatus";
    /**
     * 设备状态
     */
    public static final String NOTIFICATION_STATUS = "NotificationStatus";
    /**
     * 充电实时数据
     */
    public static final String NOTIFICATION_CHARGE_STATUS = "NotificationChargeStatus";
    /**
     * CT实时数据
     */
    public static final String NOTIFICATION_CT_VALUE = "NotificationCtValue";

    /**
     * 结果响应
     */
    public static final String NOTIFICATION_RESULT_STATUS = "NotificationResultStatus";

    /**
     * 电表数据通知
     */
    public static final String NOTIFICATION_SC_KIT_VALUE = "NotificationSCKitValue";

    /**
     * 查询SCKit 数据
     */
    public static final String NOTIFICATION_GET_SC_KIT_VALUE = "NotificationGetSCKitValue";

    /**
     * 功率配置及信号状态
     */
    public static final String NOTIFICATION_CONFIGURE_POWER_NOTIFICATION = "ConfigurePowerNotification";

    /**
     * 功率配置及信号状态
     */
    public static final String NOTIFICATION_CONFIGURE_LIMITING_CURRENT_NOTIFICATION = "ConfigureLimitingCurrentNotification";

    /**
     * 修改配置
     */
    public static final String CHANGE_CONFIGURATION = "ChangeConfiguration";

    /**
     * 获取配置
     */
    public static final String GET_CONFIGURATION = "GetConfiguration";

    /**
     * DataTransfer
     */
    public static final String DATA_TRANSFER = "DataTransfer";
}
