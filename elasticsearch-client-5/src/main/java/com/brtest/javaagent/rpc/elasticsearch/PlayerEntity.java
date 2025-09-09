package com.brtest.javaagent.rpc.elasticsearch;

public class PlayerEntity {
	private String name;
	private double height;
	private String position;

	PlayerEntity() {
	}

	PlayerEntity(String name, double height, String position) {
		this.name = name;
		this.height = height;
		this.position = position;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getHeight() {
		return height;
	}

	public void setHeight(double height) {
		this.height = height;
	}

	public String getPosition() {
		return position;
	}

	public void setPosition(String position) {
		this.position = position;
	}

	@Override
	public String toString() {
		return "PlayerEntity [name=" + name + ", height=" + height + ", position=" + position + "]";
	}

}
