package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
    var myVehicle = new Car("BMW","blue",2000,"fe");
        System.out.println(myVehicle); // se afiseaza numele clasei si un hash code

    myVehicle.start();

    }
}
