package org.example.interfaces.devices;

import org.example.interfaces.Connectable;
import org.example.interfaces.Controllable;
import org.example.interfaces.Reportable;

public abstract class SmartDevice implements Reportable,Connectable,Controllable {
    protected String deviceId;
    protected boolean isOn;

    public SmartDevice(String deviceId){
        this.deviceId = deviceId;
        this.isOn = false;
    }

    @Override
    public void turnOn() {
        this.isOn = true;
        System.out.println("Device " + deviceId + " is now ON.");
    }

    @Override
    public void turnOff() {
        this.isOn = false;
        System.out.println("Device " + deviceId + " is now OFF.");
    }

    @Override
    public void connectToNetwork(String networkId) {
        if(Connectable.isNetworkSecure(networkId)){
            System.out.println("Device " + this.deviceId + " connected to secure network: " + networkId);
        }
        else{
            System.out.println("Device " + this.deviceId + " connected to network: " + networkId);
        }
    }

    @Override
    public String getReportStatus() {
        return "Device " + this.deviceId + " is currently " + (isOn ? "ON" : "OFF");
    }
}
