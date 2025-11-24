package org.example.statics;

public final class DeviceManager {
    public static final String DEFAULT_HUB_NAME="SmartHomeHub v1.0";

    private static int devicesRegistered=0;

    private DeviceManager(){
        // Prevent instantiation
    }

    public static void registerDevice(String deviceId){
        devicesRegistered++;
        System.out.println("Device " + deviceId + " registered");
    }

    public static int getDeviceRegisteredCount(){
        return devicesRegistered;
    }

}
