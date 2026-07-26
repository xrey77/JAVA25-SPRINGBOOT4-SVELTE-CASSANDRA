package com.springboot4.microservice.cassandra.dto;

public class MfaActivateDto {

	private boolean TwoFactorEnabled;

	public boolean isTwoFactorEnabled() {
		return TwoFactorEnabled;
	}

	public void setTwoFactorEnabled(boolean twoFactorEnabled) {
		TwoFactorEnabled = twoFactorEnabled;
	}

	
	
}
