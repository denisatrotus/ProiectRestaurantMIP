package org.example.interfaces;

public interface Connectable {

    void  connectToNetwork();

   default void performDiagnostics(){
       System.out.println("Running default network diagnostics...");
   }

   static boolean isNetworkSecure(String networkId){
       return networkId != null && networkId.startsWith("SECURE_");
   }


    void connectToNetwork(String networkId);
}
