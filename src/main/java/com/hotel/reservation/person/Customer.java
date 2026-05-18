package com.hotel.reservation.person;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer extends Person {

    private int lifetimePoints = 0;
    private int redeemablePoints = 0;      

    public Customer() {
        super();
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    public void earnPoints(int points) {
        this.lifetimePoints += points;
        this.redeemablePoints += points;
    }

    public boolean redeemPoints(int points) {
        if (points > this.redeemablePoints) return false;
        this.redeemablePoints -= points;
        return true;
    }

    public String getTier() {
        if (lifetimePoints >= 3500) return "PLATINUM";
        if (lifetimePoints >= 1500) return "GOLD";
        if (lifetimePoints >= 500)  return "SILVER";
        return "BRONZE";
    }

    public int getPointsToNextTier() {
        if (lifetimePoints < 500)  return 500 - lifetimePoints;
        if (lifetimePoints < 1500) return 1500 - lifetimePoints;
        if (lifetimePoints < 3500) return 3500 - lifetimePoints;
        return 0;
    }

    public String getNextTier() {
        if (lifetimePoints < 500)  return "SILVER";
        if (lifetimePoints < 1500) return "GOLD";
        if (lifetimePoints < 3500) return "PLATINUM";
        return null;
    }

    public int getTierProgressPercent() {
        if (lifetimePoints >= 3500) return 100;
        int currentMin, currentMax;
        if (lifetimePoints < 500)       { currentMin = 0;    currentMax = 500;  }
        else if (lifetimePoints < 1500) { currentMin = 500;  currentMax = 1500; }
        else                            { currentMin = 1500; currentMax = 3500; }
        return (int) (((double)(lifetimePoints - currentMin) / (currentMax - currentMin)) * 100);
    }

    public int getLifetimePoints() { return lifetimePoints; }
    public void setLifetimePoints(int p) { this.lifetimePoints = p; }

    public int getRedeemablePoints() { return redeemablePoints; }
    public void setRedeemablePoints(int p) { this.redeemablePoints = p; }
}