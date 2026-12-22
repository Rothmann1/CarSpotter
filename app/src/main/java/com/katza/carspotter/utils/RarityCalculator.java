package com.katza.carspotter.utils;

import com.katza.carspotter.models.CarRarity;

public class RarityCalculator {

    public static CarRarity calculateRarity(String make, String model) {
        if (make == null) return CarRarity.COMMON;

        String normalizedMake = make.trim().toLowerCase();
        String normalizedModel = model != null ? model.toLowerCase() : "";

        // Mythic: Hypercars & Ultra-Exotics
        if (normalizedMake.contains("bugatti") ||
                normalizedMake.contains("koenigsegg") ||
                normalizedMake.contains("pagani") ||
                normalizedMake.contains("rimac") ||
                normalizedMake.contains("ssc") ||
                normalizedMake.contains("czinger") ||
                normalizedMake.contains("gordon murray") ||
                normalizedMake.contains("zenvo") ||
                normalizedMake.contains("w motors") ||
                normalizedMake.contains("ares") ||
                (normalizedMake.contains("mclaren") && normalizedModel.contains("p1"))) {
            return CarRarity.MYTHIC;
        }

        // Legendary: Supercars & Exotic Luxury
        if (normalizedMake.contains("ferrari") ||
                normalizedMake.contains("lamborghini") ||
                normalizedMake.contains("rolls-royce") ||
                normalizedMake.contains("bentley") ||
                normalizedMake.contains("aston martin") ||
                normalizedMake.contains("maserati") ||
                normalizedMake.contains("mclaren") ||
                normalizedMake.contains("corvette") ||
                normalizedMake.contains("shelby")) {
            return CarRarity.LEGENDARY;
        }

        // Epic: High-performance & Sports
        if (normalizedMake.contains("porsche") ||
                (normalizedMake.contains("tesla") && (normalizedModel.contains("plaid") || normalizedModel.contains("roadster"))) ||
                (normalizedMake.contains("bmw") && normalizedModel.contains("m")) ||
                (normalizedMake.contains("mercedes") && normalizedModel.contains("amg")) ||
                normalizedMake.contains("lotus") ||
                normalizedMake.contains("acura") ||
                normalizedMake.contains("nissan") ||
                normalizedMake.contains("dodge") ||
                normalizedMake.contains("ford") ||
                normalizedMake.contains("cadillac") ||
                normalizedMake.contains("genesis")) {
            return CarRarity.EPIC;
        }

        // Rare: Premium & Sport trims
        if (normalizedMake.contains("audi") ||
                normalizedMake.contains("lexus") ||
                normalizedMake.contains("alfa romeo") ||
                normalizedMake.contains("volvo") ||
                normalizedMake.contains("jaguar") ||
                normalizedMake.contains("land rover") ||
                normalizedMake.contains("lincoln") ||
                normalizedMake.contains("infiniti") ||
                normalizedMake.contains("mazda") ||
                normalizedMake.contains("volkswagen") ||
                normalizedMake.contains("hyundai") ||
                normalizedMake.contains("kia")) {
            return CarRarity.RARE;
        }

        // Uncommon: Less common daily drivers / SUVs / Trucks
        if (normalizedMake.contains("subaru") ||
                normalizedMake.contains("jeep") ||
                normalizedMake.contains("mini") ||
                normalizedMake.contains("honda") ||
                normalizedMake.contains("toyota") ||
                normalizedMake.contains("chevrolet") ||
                normalizedMake.contains("mitsubishi")) {
            return CarRarity.UNCOMMON;
        }

        // Default: Common
        return CarRarity.COMMON;
    }
}
