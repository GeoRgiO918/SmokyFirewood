package com.firewood.firewood;

import net.minecraft.util.StringRepresentable;

public enum FirewoodType implements StringRepresentable {
	OAK("oak"),
	SPRUCE("spruce"),
	BIRCH("birch"),
	JUNGLE("jungle"),
	ACACIA("acacia"),
	DARK_OAK("dark_oak"),
	MANGROVE("mangrove"),
	CHERRY("cherry"),
	PALE_OAK("pale_oak");

	private final String serializedName;

	FirewoodType(String serializedName) {
		this.serializedName = serializedName;
	}

	@Override
	public String getSerializedName() {
		return serializedName;
	}
}
