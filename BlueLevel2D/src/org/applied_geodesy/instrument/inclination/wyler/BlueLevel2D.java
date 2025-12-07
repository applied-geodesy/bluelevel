package org.applied_geodesy.instrument.inclination.wyler;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.applied_geodesy.instrument.inclination.InclinationParameterType;
import org.applied_geodesy.instrument.inclination.InclinationParameters;
import org.applied_geodesy.io.rxtx.ReceiveDataType;
import org.applied_geodesy.io.rxtx.ReceiverExchangeable;
import org.applied_geodesy.io.rxtx.RxTx;
import org.applied_geodesy.io.rxtx.RxTxReturnable;

public class BlueLevel2D implements RxTxReturnable, ReceiverExchangeable {
	private final static String REQUEST = "p";
	private Pattern pattern = Pattern.compile(".*\\d{1,3}\\s+\\w{5}Dx\\s+([+|-]?\\d+\\.\\d{6})\\s+\\w{5}Dy\\s+([+|-]?\\d+\\.\\d{6})\\s+");
	private long timeOut = 2000L;
	private RxTx connRxTx;
	private StringBuffer responseMessage = new StringBuffer();
	private String message = new String();
	
	public BlueLevel2D(RxTx connRxTx) {
		this.connRxTx = connRxTx;
		this.connRxTx.setReceiveDataType(ReceiveDataType.BYTE_ARRAY);
	}
	
	/**
	 * Frage aktuelle Messwerte ab
	 * 
	 * @throws IOException
	 */
	private void detectMeasuredValues() throws IOException {
		this.connRxTx.transmit(REQUEST.getBytes());
	}
	
	/**
	 * Werte Antwort aus und ermittle Messwerte
	 * @param message
	 * @return readings
	 * @throws NumberFormatException
	 */
	private InclinationParameters getReadings(String message) throws NumberFormatException {
		// Empfangene Nachricht [sss xxxxxtt sn.nnnnnn xxxxxtt sn.nnnnnn <cr>]
        // 133 S1988Dx -0.002003 S1988Dy +0.002741
		Matcher matcher = this.pattern.matcher(message);
		double incX = 0, incY = 0;
		if (matcher != null && matcher.find() && matcher.groupCount() == 2) {
    		incX = Double.parseDouble(matcher.group(1));
	    	incY = Double.parseDouble(matcher.group(2));
			
			InclinationParameters params = new InclinationParameters();
	    	params.add(InclinationParameterType.INCLINATION_X, incX);
	    	params.add(InclinationParameterType.INCLINATION_Y, incY);
	    	
	    	return params;
		}
		
		return null;
	}
	
	public InclinationParameters getInclinationParameters() throws IOException, InterruptedException, NumberFormatException {
		this.responseMessage.setLength(0);
		this.message = new String();
		// Ermittle Messwerte
		this.detectMeasuredValues();
		synchronized( this.connRxTx ) {
			if (this.timeOut > 0)
				this.connRxTx.wait(this.timeOut);
			else
				this.connRxTx.wait();
		}
		// Zerlege die Antwort in Messwerte
		return this.getReadings(this.message);
	}

	@Override
	public void receive(byte[] bytesRX) throws IOException {
		this.responseMessage.append(new String(bytesRX));

        if (this.responseMessage.toString().matches(this.pattern.pattern())) {
        	this.message = this.responseMessage.toString();
        	this.responseMessage.setLength(0);
        	synchronized(this.connRxTx){
        		this.connRxTx.notify();
        	}
        }
        if (this.responseMessage.toString().lastIndexOf((char)13) >= 0)
        	this.responseMessage.setLength(0);
	}

	@Override
	public void receive(int intRX) throws IOException {
		throw new IOException("Error, unsupported method call. Use receive(byte[] bytesRX) for data transfer.");
	}

	@Override
	public RxTx getRxTx() {
		return this.connRxTx;
	}
}
