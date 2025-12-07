package org.applied_geodesy.instrument.inclination.wyler.test;

import org.applied_geodesy.instrument.inclination.InclinationParameters;
import org.applied_geodesy.instrument.inclination.wyler.BlueLevel2D;
import org.applied_geodesy.io.rxtx.serialcomm.JSerialCommunicator;

import com.fazecast.jSerialComm.SerialPort;

public class BlueLevel2DJSerialComm {
	
	public static void main(String[] args) {
		System.out.println("Starte Messung via BlueLevel2DJSerialComm");
		
		JSerialCommunicator comm = new JSerialCommunicator();
		comm.setSerialPort(SerialPort.getCommPort("COM5"));
		comm.setBaudRate(9600);
		// Einstellungen vom Hersteller
		comm.setDataBits(7);
		comm.setStopBits(SerialPort.TWO_STOP_BITS);
		comm.setParity(SerialPort.NO_PARITY);

		BlueLevel2D inclinationSensor = new BlueLevel2D(comm);
		comm.addReceiver(inclinationSensor);
		if (comm.open()) {
			try {
				int i=1;
				while (i++ < 20) {
					InclinationParameters parameters = inclinationSensor.getInclinationParameters();
					System.out.println(parameters);
					Thread.sleep(500);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			finally {
				comm.close();
				comm.removeReceiver(inclinationSensor);
			}
		}
	}
	
}
