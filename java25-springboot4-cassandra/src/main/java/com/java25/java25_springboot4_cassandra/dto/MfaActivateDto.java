package com.java25.java25_springboot4_cassandra.dto;

public class MfaActivateDto {

	private boolean TwoFactorEnabled;

	public boolean isTwoFactorEnabled() {
		return TwoFactorEnabled;
	}

	public void setTwoFactorEnabled(boolean twoFactorEnabled) {
		TwoFactorEnabled = twoFactorEnabled;
	}

	
	
}
