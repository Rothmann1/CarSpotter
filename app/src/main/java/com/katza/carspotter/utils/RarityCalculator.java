package com.katza.carspotter.utils;

import com.katza.carspotter.models.CarRarity;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public class RarityCalculator {

    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALNUM_PATTERN = Pattern.compile("[^a-z0-9]+");
    private static final Pattern BMW_TRUE_M_PATTERN =
            Pattern.compile("\\b(?:m\\s?[2-8]|x[3-6]\\s?m|z[34]\\s?m|m\\s?(?:coupe|roadster)|xm)\\b");
    private static final Pattern MERCEDES_AMG_NUMBER_PATTERN =
            Pattern.compile("\\b(?:a|b|c|e|s|g|cl|cla|cle|cls|clk|sl|slc|slk|gl|gla|glb|glc|gle|gls|ml|r|gt)\\s?(?:45|55|63|65)s?\\b");
    private static final Pattern PORSCHE_CLASSIC_911_PATTERN =
            Pattern.compile("\\b(?:930|964|993|996|997|991|992)\\b");

    // Cosmetic trim packages that should not inflate a base model's rarity.
    private static final String[] APPEARANCE_PACKAGES = {
            "amg line", "amg styling", "amg package",
            "m sport",
            "s line", "r s line", "rs line",
            "gt line", "n line", "st line", "f sport", "gr sport",
            "r line", "r design", "fr line", "trd sport", "sport line"
    };

    public static CarRarity calculateRarity(String make, String model) {
        if (make == null) return CarRarity.COMMON;

        String normalizedMake = normalize(make);
        if (normalizedMake.isEmpty()) return CarRarity.COMMON;

        String paddedMake = pad(normalizedMake);
        String normalizedModel = normalize(model);
        String paddedModel = stripAppearancePackages(pad(normalizedModel));

        // ------------------------------------------------------------------
        // Tuner / Coachbuilder makes checked before parent brands
        // ------------------------------------------------------------------
        if (isMake(paddedMake, "singer", "gunther werks", "tuthill", "kimera", "prodrive")) {
            return CarRarity.MYTHIC;
        }
        if (isMake(paddedMake, "ruf")) {
            if (hasAny(paddedModel, "ctr", "yellowbird", "ctr3", "scr")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "brabus", "mansory")) {
            if (hasAny(paddedModel, "rocket", "crawler", "p900", "900")) {
                return CarRarity.LEGENDARY;
            }
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "alpina")) {
            if (hasAny(paddedModel, "roadster v8", "z8", "b8 gt")) {
                return CarRarity.LEGENDARY;
            }
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "shelby", "shelby american")) {
            if (hasAny(paddedModel, "427", "daytona coupe", "289")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "abarth")) {
            return calculateAbarthRarity(paddedModel);
        }
        if (isMake(paddedMake, "hsv", "holden special vehicles")) {
            if (hasAny(paddedModel, "w1", "gtsr w1")) {
                return CarRarity.LEGENDARY;
            }
            return CarRarity.EPIC;
        }

        // ------------------------------------------------------------------
        // Always-Mythic hypercar & ultra-bespoke makes
        // ------------------------------------------------------------------
        if (isMake(paddedMake,
                "bugatti", "koenigsegg", "pagani", "rimac", "ssc", "shelby supercars",
                "czinger", "gordon murray", "gma", "zenvo", "w motors", "wmotors",
                "ares", "ares design", "ares modena",
                "apollo", "gumpert", "brabham", "pininfarina", "delage",
                "hispano suiza", "isotta fraschini", "nilu", "vector",
                "mazzanti", "arrinera", "trion", "devel", "aspark", "drako",
                "caparo", "tucker", "duesenberg", "bizzarrini",
                "glickenhaus", "scg", "italdesign", "marussia", "spada",
                "praga", "red bull", "karlmann", "delahaye", "talbot lago")) {
            return CarRarity.MYTHIC;
        }

        // ------------------------------------------------------------------
        // Hypercar / Supercar / Ultra-luxury makes with model tiers
        // ------------------------------------------------------------------
        if (isMake(paddedMake, "mclaren")) {
            if (hasAny(paddedModel, "f1", "p1", "speedtail", "senna", "elva", "sabre", "solus", "w1")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "ferrari")) {
            if (hasAny(paddedModel,
                    "250 gto", "250 gt", "275 gtb", "288 gto",
                    "f40", "f50", "enzo", "laferrari", "f80",
                    "monza sp1", "monza sp2", "daytona sp3",
                    "fxx", "fxx k", "599xx", "p80 c",
                    "sp48", "sp38", "sp51", "j50", "sergio")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "lamborghini")) {
            if (hasAny(paddedModel,
                    "miura", "countach", "reventon", "sesto elemento",
                    "veneno", "centenario", "sian", "essenza")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "urus")) {
                return CarRarity.EPIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "rolls royce")) {
            if (hasAny(paddedModel, "boat tail", "droptail", "sweptail", "phantom iv", "silver ghost")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "bentley")) {
            if (hasAny(paddedModel, "bacalar", "batur", "blower", "speed six")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "bentayga")) {
                return CarRarity.EPIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "aston martin")) {
            if (hasAny(paddedModel,
                    "one 77", "valkyrie", "vulcan", "victor", "valour", "valiant",
                    "cc100", "db4 gt", "db5", "dbr22", "zagato", "v12 speedster")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "dbx")) {
                return CarRarity.EPIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "hennessey")) {
            if (hasAny(paddedModel, "venom gt", "venom f5")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "de tomaso", "detomaso")) {
            if (hasAny(paddedModel, "p72", "p900")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "ac", "ac cars")) {
            if (hasAny(paddedModel, "427", "289")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "saleen")) {
            if (hasAny(paddedModel, "s7")) {
                return CarRarity.MYTHIC;
            }
            return CarRarity.EPIC;
        }

        // Other always-Legendary boutique, exotic & historic makes
        if (isMake(paddedMake,
                "spyker", "noble", "radical", "bac", "ariel", "donkervoort",
                "ultima", "wiesmann", "dallara", "rezvani", "dartz",
                "panoz", "mosler", "rossion", "iso", "lagonda", "facel vega",
                "monteverdi", "bristol", "venturi", "melkus",
                "packard", "auburn", "cord", "pierce arrow", "stutz", "excalibur",
                "delorean", "dmc", "touring superleggera", "bertone", "nichols", "zagato")) {
            return CarRarity.LEGENDARY;
        }

        // ------------------------------------------------------------------
        // Sports, luxury & mainstream makes with model-level rarity overrides
        // ------------------------------------------------------------------
        if (isMake(paddedMake, "maserati")) {
            return calculateMaseratiRarity(paddedModel);
        }
        if (isMake(paddedMake, "lotus")) {
            return calculateLotusRarity(paddedModel);
        }
        if (isMake(paddedMake, "porsche")) {
            return calculatePorscheRarity(paddedModel);
        }
        if (isMake(paddedMake, "mercedes", "mercedes benz", "mercedes amg", "mercedes maybach", "maybach")) {
            return calculateMercedesRarity(paddedMake, paddedModel);
        }
        if (isMake(paddedMake, "bmw")) {
            return calculateBmwRarity(paddedModel);
        }
        if (isMake(paddedMake, "audi")) {
            return calculateAudiRarity(paddedModel);
        }
        if (isMake(paddedMake, "alfa romeo")) {
            return calculateAlfaRomeoRarity(paddedModel);
        }
        if (isMake(paddedMake, "lexus")) {
            return calculateLexusRarity(paddedModel);
        }
        if (isMake(paddedMake, "jaguar")) {
            return calculateJaguarRarity(paddedModel);
        }
        if (isMake(paddedMake, "land rover", "range rover")) {
            return calculateLandRoverRarity(paddedMake, paddedModel);
        }
        if (isMake(paddedMake, "corvette")) {
            return calculateCorvetteRarity(paddedModel);
        }
        if (isMake(paddedMake, "ford")) {
            return calculateFordRarity(paddedModel);
        }
        if (isMake(paddedMake, "chevrolet", "chevy")) {
            return calculateChevroletRarity(paddedModel);
        }
        if (isMake(paddedMake, "dodge")) {
            return calculateDodgeRarity(paddedModel);
        }
        if (isMake(paddedMake, "nissan")) {
            return calculateNissanRarity(paddedModel);
        }
        if (isMake(paddedMake, "toyota")) {
            return calculateToyotaRarity(paddedModel);
        }
        if (isMake(paddedMake, "honda")) {
            return calculateHondaRarity(paddedModel);
        }
        if (isMake(paddedMake, "acura")) {
            return calculateAcuraRarity(paddedModel);
        }
        if (isMake(paddedMake, "mazda")) {
            return calculateMazdaRarity(paddedModel);
        }
        if (isMake(paddedMake, "subaru")) {
            return calculateSubaruRarity(paddedModel);
        }
        if (isMake(paddedMake, "mitsubishi")) {
            return calculateMitsubishiRarity(paddedModel);
        }
        if (isMake(paddedMake, "tesla")) {
            return calculateTeslaRarity(paddedModel);
        }
        if (isMake(paddedMake, "volkswagen", "vw")) {
            return calculateVolkswagenRarity(paddedModel);
        }
        if (isMake(paddedMake, "hyundai")) {
            return calculateHyundaiRarity(paddedModel);
        }
        if (isMake(paddedMake, "kia")) {
            return calculateKiaRarity(paddedModel);
        }
        if (isMake(paddedMake, "genesis")) {
            return hasAny(paddedModel, "magma", "g90", "x gran") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "cadillac")) {
            return calculateCadillacRarity(paddedModel);
        }
        if (isMake(paddedMake, "lincoln")) {
            return calculateLincolnRarity(paddedModel);
        }
        if (isMake(paddedMake, "infiniti")) {
            return calculateInfinitiRarity(paddedModel);
        }
        if (isMake(paddedMake, "volvo")) {
            return calculateVolvoRarity(paddedModel);
        }
        if (isMake(paddedMake, "mini")) {
            return calculateMiniRarity(paddedModel);
        }
        if (isMake(paddedMake, "jeep")) {
            return calculateJeepRarity(paddedModel);
        }
        if (isMake(paddedMake, "lancia")) {
            return calculateLanciaRarity(paddedModel);
        }
        if (isMake(paddedMake, "alpine")) {
            return hasAny(paddedModel, "ultime") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "tvr")) {
            return hasAny(paddedModel, "sagaris", "speed 12", "typhon") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "morgan")) {
            return hasAny(paddedModel, "aeromax", "midsummer", "aero gt") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "ktm")) {
            return hasAny(paddedModel, "gt xr", "gtxr") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "mitsuoka")) {
            return hasAny(paddedModel, "orochi") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "tatra")) {
            return hasAny(paddedModel, "603", "87", "77", "97") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "caterham", "westfield", "ginetta", "marcos", "jensen",
                "vanderhall", "bitter", "zimmer", "hiphi", "faraday future", "bollinger")) {
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "polestar")) {
            return (normalizedModel.equals("1") || hasAny(paddedModel, "polestar 1"))
                    ? CarRarity.LEGENDARY : CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "lucid")) {
            return hasAny(paddedModel, "sapphire") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "nio")) {
            return hasAny(paddedModel, "ep9") ? CarRarity.MYTHIC : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "yangwang")) {
            return hasAny(paddedModel, "u9") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "karma")) {
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "fisker")) {
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "hummer")) {
            return hasAny(paddedModel, "h1", "ev") ? CarRarity.LEGENDARY : CarRarity.EPIC;
        }
        if (isMake(paddedMake, "rivian")) {
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "ineos", "canoo", "lordstown", "scout",
                "polaris", "morris", "innocenti", "simca", "trabant", "wartburg", "yugo")) {
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "datsun")) {
            if (hasAny(paddedModel, "432", "z432")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "240z", "260z", "280z", "2000", "510", "fairlady")) {
                return CarRarity.EPIC;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "austin healey")) {
            return hasAny(paddedModel, "3000", "100") ? CarRarity.LEGENDARY : CarRarity.RARE;
        }
        if (isMake(paddedMake, "austin")) {
            return hasAny(paddedModel, "mini", "cooper") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "sunbeam")) {
            return hasAny(paddedModel, "tiger") ? CarRarity.LEGENDARY : CarRarity.RARE;
        }
        if (isMake(paddedMake, "triumph")) {
            return hasAny(paddedModel, "tr5", "tr250", "italia") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "autobianchi")) {
            return hasAny(paddedModel, "abarth") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "studebaker")) {
            return hasAny(paddedModel, "avanti") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "amc", "american motors")) {
            return hasAny(paddedModel, "amx", "javelin", "rebel machine") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "buick")) {
            if (hasAny(paddedModel, "gnx", "grand national")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "t type", "riviera", "wildcat")) {
                return CarRarity.EPIC;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "gmc")) {
            if (hasAny(paddedModel, "syclone", "typhoon", "hummer ev")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "yukon", "at4x", "denali ultimate")) {
                return CarRarity.RARE;
            }
            if (hasAny(paddedModel, "sierra", "savana")) {
                return CarRarity.COMMON;
            }
            return CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "ram")) {
            if (hasAny(paddedModel, "trx", "srt 10", "srt10")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "rho", "power wagon", "rebel")) {
                return CarRarity.RARE;
            }
            return CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "chrysler")) {
            if (hasAny(paddedModel, "viper", "prowler")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "300c srt8", "300 srt8", "300 srt", "srt 6", "srt6", "srt8")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "crossfire", "300c", "imperial")) {
                return CarRarity.RARE;
            }
            return CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "pontiac")) {
            if (hasAny(paddedModel, "gto judge", "judge", "firehawk", "super duty")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "gto", "firebird", "trans am", "solstice gxp", "g8 gxp", "fiero gt")) {
                return CarRarity.EPIC;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "plymouth")) {
            if (hasAny(paddedModel, "superbird", "hemi cuda", "aar cuda")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "prowler")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "barracuda", "cuda", "road runner", "gtx")) {
                return CarRarity.EPIC;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "oldsmobile")) {
            if (hasAny(paddedModel, "hurst", "442", "toronado")) {
                return CarRarity.EPIC;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "mercury")) {
            if (hasAny(paddedModel, "eliminator", "marauder")) {
                return CarRarity.EPIC;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "saab")) {
            if (hasAny(paddedModel, "sonett", "viggen", "turbo x", "900 turbo")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "aero", "900")) {
                return CarRarity.RARE;
            }
            return CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "fiat")) {
            if (normalizedModel.equals("8v") || normalizedModel.equals("fiat 8v")
                    || hasAny(paddedModel, "otto vu", "8v supersonica")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "dino")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "abarth")) {
                return calculateAbarthRarity(paddedModel);
            }
            if (hasAny(paddedModel, "x1 9", "coupe turbo", "barchetta", "124 spider")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "peugeot")) {
            if (hasAny(paddedModel, "205 t16", "205 turbo 16")) {
                return CarRarity.MYTHIC;
            }
            if (hasAny(paddedModel, "205 gti", "306 rallye", "306 gti", "405 mi16", "308 gti", "rcz r")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "rcz", "208 gti", "206 gti")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "renault")) {
            if (hasAny(paddedModel, "r5 turbo", "5 turbo", "turbo 2", "clio v6")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "megane rs", "clio rs", "clio williams", "sport spider", "avantime", "alpine")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "twingo rs", "gt turbo")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "citroen")) {
            if (hasAny(paddedModel, "sm")) {
                return CarRarity.EPIC;
            }
            if (normalizedModel.equals("ds")
                    || hasAny(paddedModel, "ds19", "ds21", "ds23", "id19", "traction avant", "2cv", "cx", "mehari")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "opel", "vauxhall")) {
            if (hasAny(paddedModel, "lotus omega", "lotus carlton")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "speedster", "vx220", "manta 400", "monaro", "maloo")) {
                return CarRarity.EPIC;
            }
            if (normalizedModel.equals("gt") || hasAny(paddedModel, "opc", "vxr", "calibra turbo", "gt roadster")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "holden")) {
            if (hasAny(paddedModel, "w1", "gtsr w1")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "gts", "gtsr", "maloo", "monaro", "clubsport", "senator")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "ss")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "mg", "mg motor", "morris garages")) {
            if (hasAny(paddedModel, "mga", "tc", "td", "tf")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "mgb", "mgc", "midget", "cyberster")) {
                return CarRarity.RARE;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "suzuki")) {
            if (hasAny(paddedModel, "cappuccino")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "jimny", "swift sport")) {
                return CarRarity.UNCOMMON;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "isuzu")) {
            if (hasAny(paddedModel, "vehicross")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "impulse rs")) {
                return CarRarity.RARE;
            }
            if (hasAny(paddedModel, "trooper", "amigo")) {
                return CarRarity.UNCOMMON;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "daihatsu")) {
            return hasAny(paddedModel, "copen") ? CarRarity.RARE : CarRarity.COMMON;
        }
        if (isMake(paddedMake, "saturn")) {
            return hasAny(paddedModel, "sky") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "scion")) {
            return hasAny(paddedModel, "fr s", "frs") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "eagle")) {
            return hasAny(paddedModel, "talon") ? CarRarity.EPIC : CarRarity.RARE;
        }
        if (isMake(paddedMake, "smart")) {
            if (hasAny(paddedModel, "crossblade")) {
                return CarRarity.EPIC;
            }
            if (hasAny(paddedModel, "roadster")) {
                return CarRarity.RARE;
            }
            return CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "cupra")) {
            return hasAny(paddedModel, "vz5") ? CarRarity.RARE : CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "seat")) {
            return hasAny(paddedModel, "cupra") ? CarRarity.UNCOMMON : CarRarity.COMMON;
        }
        if (isMake(paddedMake, "skoda")) {
            return hasAny(paddedModel, "rs", "vrs") ? CarRarity.UNCOMMON : CarRarity.COMMON;
        }
        if (isMake(paddedMake, "xiaomi")) {
            if (hasAny(paddedModel, "su7 ultra")) {
                return CarRarity.LEGENDARY;
            }
            return CarRarity.EPIC;
        }
        if (isMake(paddedMake, "zeekr")) {
            return hasAny(paddedModel, "001 fr") ? CarRarity.EPIC : CarRarity.UNCOMMON;
        }
        if (isMake(paddedMake, "hongqi")) {
            if (hasAny(paddedModel, "l5", "ca770", "golden sunflower")) {
                return CarRarity.LEGENDARY;
            }
            return CarRarity.RARE;
        }
        if (isMake(paddedMake, "byd")) {
            if (hasAny(paddedModel, "yangwang u9")) {
                return CarRarity.LEGENDARY;
            }
            if (hasAny(paddedModel, "yangwang u8")) {
                return CarRarity.EPIC;
            }
            return CarRarity.COMMON;
        }
        if (isMake(paddedMake, "gaz")) {
            return hasAny(paddedModel, "chaika", "m13") ? CarRarity.EPIC : CarRarity.COMMON;
        }

        // Uncommon makes (sold in Israel in smaller volumes than mainstream brands)
        if (isMake(paddedMake,
                "ds", "ds automobiles", "rover", "lynk co", "lynk and co",
                "xpeng", "li auto", "lixiang", "avatr", "aito", "voyah",
                "denza", "wey", "vinfast", "togg", "zastava")) {
            return CarRarity.UNCOMMON;
        }

        // Common mainstream makes in Israel (including popular Chinese EVs/SUVs)
        if (isMake(paddedMake,
                "dacia", "lada", "ssangyong", "kgm", "kg mobility",
                "geely", "chery", "haval", "great wall", "gwm", "maxus",
                "changan", "gac", "jac", "dfsk", "dongfeng", "faw", "baic",
                "jetour", "omoda", "jaecoo", "ora", "leapmotor", "skywell",
                "eveasy", "neta", "aiways", "seres", "tata", "mahindra", "maruti",
                "proton", "perodua", "geo", "fso", "uaz", "moskvitch", "zaz",
                "iveco", "scania", "daf", "hino", "fuso", "mack",
                "kenworth", "peterbilt", "freightliner", "force", "ikco", "saipa")) {
            return CarRarity.COMMON;
        }

        return CarRarity.COMMON;
    }

    // ----------------------------------------------------------------------
    // Per-make rarity calculators
    // ----------------------------------------------------------------------

    private static CarRarity calculateMaseratiRarity(String m) {
        if (hasAny(m, "mc12")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "mc20", "gt2 stradale", "bora", "mistral", "3500 gt",
                "khamsin", "merak", "birdcage", "250f", "a6g")) {
            return CarRarity.LEGENDARY;
        }
        return CarRarity.EPIC;
    }

    private static CarRarity calculateLotusRarity(String m) {
        if (hasAny(m, "evija")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "3 eleven", "2 eleven", "gt1", "esprit v8", "sport 350")) {
            return CarRarity.LEGENDARY;
        }
        return CarRarity.EPIC;
    }

    private static CarRarity calculatePorscheRarity(String m) {
        if (hasAny(m, "918", "carrera gt", "959", "gt1", "917", "935")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m,
                "gt3 rs", "gt3rs", "gt2 rs", "gt2rs", "gt2", "gt3",
                "gt4 rs", "gt4rs", "spyder rs",
                "turbo s", "turbo gt", "speedster", "sport classic",
                "dakar", "911 s t", "911 r", "911r", "356",
                "930 turbo", "964 turbo", "993 turbo")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m,
                "911", "gt4", "spyder", "targa", "carrera 4", "carrera s", "carrera gts",
                "taycan turbo", "panamera turbo", "panamera gts",
                "cayenne turbo", "cayenne gts", "macan turbo", "macan gts",
                "928", "944 turbo", "968")
                || PORSCHE_CLASSIC_911_PATTERN.matcher(m).find()) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateMercedesRarity(String paddedMake, String m) {
        if (hasAny(m, "amg one", "project one", "clk gtr", "300 sl", "300sl", "slr", "6x6", "exelero")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m,
                "sls", "black series", "gt r", "gt 63 pro",
                "g 500 4x4", "g 550 4x4", "g 63 4x4", "4x4 squared", "4x4 2",
                "190e evo", "evo ii", "500e", "500 e", "hammer", "clk dtm",
                "landaulet", "600 pullman", "600 grosser",
                "sl 65", "sl65", "s 65", "s65", "g 65", "g65", "cl 65", "cl65")) {
            return CarRarity.LEGENDARY;
        }
        if (isMake(paddedMake, "maybach", "mercedes maybach")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "maybach")) {
            return CarRarity.LEGENDARY;
        }
        if (MERCEDES_AMG_NUMBER_PATTERN.matcher(m).find()
                || hasAny(m,
                "amg gt", "gt 63", "gt63", "gt 55", "gt55", "gt 53", "gt53", "gt 43", "gt43",
                "g class", "g wagon", "g 300", "g 320", "g 350", "g 400", "g 450",
                "g 500", "g500", "g 550", "g550", "g 580", "g580",
                "s 680", "s680", "s 600", "s600", "sl 600", "cl 600",
                "c 36", "e 36", "e 60", "unimog")
                || isMake(paddedMake, "mercedes amg")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "sprinter", "vito", "citan", "metris", "vaneo", "vario", "atego", "actros")) {
            return CarRarity.COMMON;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateBmwRarity(String m) {
        if (hasAny(m, "m1", "507", "z8", "3 0 csl", "skytop")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m,
                "m4 csl", "m3 csl", "m3 gts", "m4 gts", "m5 cs",
                "m3 cs", "m4 cs", "m2 cs", "1m", "1 series m", "850csi")) {
            return CarRarity.LEGENDARY;
        }
        if (BMW_TRUE_M_PATTERN.matcher(m).find() || hasAny(m, "i8", "z1", "alpina")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateAudiRarity(String m) {
        if (hasAny(m, "sport quattro")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "r8", "rs2", "rs6 avant gt", "ur quattro")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m,
                "rs3", "rs 3", "rs4", "rs 4", "rs5", "rs 5", "rs6", "rs 6", "rs7", "rs 7",
                "rs q3", "rsq3", "rs q8", "rsq8", "tt rs", "ttrs", "e tron gt", "s8")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateAlfaRomeoRarity(String m) {
        if (hasAny(m, "33 stradale", "tipo 33")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "8c", "giulia gta", "gtam", "sz", "rz", "montreal", "tz")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "4c", "quadrifoglio", "qv", "gtv6", "156 gta", "147 gta")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateLexusRarity(String m) {
        if (hasAny(m, "lfa")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "lc 500", "lc500", "lc 500h", "lc500h",
                "rc f", "rcf", "gs f", "gsf", "is f", "isf", "is 500", "is500")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateJaguarRarity(String m) {
        if (hasAny(m, "xj220", "xkss", "d type", "c type", "xjr 15", "lightweight")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "e type", "xkr s gt", "project 7", "project 8", "f type svr",
                "xk120", "xk140", "xk150")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "f type", "xkr", "xfr", "xjr", "f pace svr", "xk8", "s type r")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateLandRoverRarity(String paddedMake, String m) {
        if (hasAny(m, "works v8", "octa", "carmel", "svautobiography", "sv autobiography",
                "series i", "series ii", "series iii")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "svr", "defender v8", "range rover sv")
                || (isMake(paddedMake, "range rover") && hasAny(m, "sv"))) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateCorvetteRarity(String m) {
        if (hasAny(m, "zr1", "zr 1", "z06", "split window")) {
            return CarRarity.LEGENDARY;
        }
        return CarRarity.EPIC;
    }

    private static CarRarity calculateFordRarity(String m) {
        if (hasAny(m, "gt40", "gt 40", "rs200", "cobra 427", "daytona coupe")) {
            return CarRarity.MYTHIC;
        }
        if (m.equals(" gt ")
                || hasAny(m, "ford gt", "gt heritage", "gt carbon", "gt mk",
                "shelby", "gt500", "gt350", "cobra", "mustang gtd", "raptor r")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m,
                "focus rs", "escort rs", "sierra rs", "sierra cosworth",
                "f 150 raptor", "f150 raptor", "bronco raptor", "ranger raptor", "raptor",
                "mustang gt", "mach 1", "boss 302", "boss 429", "bullitt", "dark horse",
                "svt lightning", "thunderbird")) {
            return CarRarity.EPIC;
        }
        if ((hasAny(m, "mustang") && !hasAny(m, "mach e"))
                || hasAny(m, "focus st", "fiesta st", "puma st", "probe gt", "lightning")
                || (hasAny(m, "bronco") && !hasAny(m, "bronco sport"))) {
            return CarRarity.RARE;
        }
        if (hasAny(m, "bronco sport")) {
            return CarRarity.UNCOMMON;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateChevroletRarity(String m) {
        if (hasAny(m, "corvette")) {
            return calculateCorvetteRarity(m);
        }
        if (hasAny(m, "zl1 1le", "copo", "yenko", "chevelle ss 454")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m,
                "camaro",
                "impala ss", "chevelle", "nova ss", "el camino", "bel air",
                "monte carlo ss", "cobalt ss", "trailblazer ss", "silverado zr2",
                "colorado zr2", "454 ss", "super sport")
                || m.equals(" ss ")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "tahoe", "suburban", "ssr", "hhr ss")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateDodgeRarity(String m) {
        if (hasAny(m, "viper", "demon")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "hellcat", "redeye", "super stock", "jailbreak",
                "scat pack", "srt", "srt4", "srt 4", "srt8", "srt 8", "srt10", "srt 10",
                "stealth r t", "r t")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "ram")) {
            return CarRarity.UNCOMMON;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateNissanRarity(String m) {
        if (hasAny(m, "r390", "gt r50", "gtr50")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "skyline gt r", "skyline gtr", "gt r nismo", "gtr nismo",
                "r32 gt r", "r33 gt r", "r34 gt r",
                "kpgc10", "kpgc110", "hakosuka", "kenmeri", "2000gt r")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "gt r", "gtr", "300zx", "silvia", "400z", "z nismo", "pulsar gti r", "figaro")
                || m.equals(" z ")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "350z", "370z", "240sx", "180sx", "200sx",
                "240z", "260z", "280z", "280zx", "skyline", "fairlady", "stagea", "pao", "s cargo")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateToyotaRarity(String m) {
        if (hasAny(m, "2000gt", "2000 gt", "gt one")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "century", "mega cruiser", "fj40", "fj 40", "supra a80", "supra mk4", "supra mkiv")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m,
                "supra", "gr86", "gr 86", "gt86", "gt 86",
                "gr corolla", "gr yaris", "mr2", "ae86",
                "sprinter trueno", "corolla levin", "celica gt four", "celica all trac",
                "chaser", "soarer", "aristo")
                || m.equals(" 86 ")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "celica", "fj cruiser", "land cruiser", "crown",
                "trd pro", "matrix xrs", "corolla xrs", "mark ii", "starlet gt", "glanza", "sera")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateHondaRarity(String m) {
        if (hasAny(m, "nsx r", "nsxr", "nsx type r")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "nsx", "s2000 cr", "s800", "s600", "s500", "type r limited")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "s2000", "type r", "crx si", "s660", "beat", "euro r")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "civic si", "prelude", "crx", "cr z", "crz", "del sol", "element", "acty")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateAcuraRarity(String m) {
        if (hasAny(m, "nsx r", "nsxr", "nsx type r")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "nsx")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "type r", "type s")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateMazdaRarity(String m) {
        if (hasAny(m, "787b", "cosmo 110s", "spirit r", "autozam", "az 1")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "rx 7", "rx7", "mazdaspeed", "mazdaspeed3", "mazdaspeed6",
                "3 mps", "6 mps", "eunos cosmo")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "mx 5", "mx5", "miata", "rx 8", "rx8", "323 gt r", "cosmo")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateSubaruRarity(String m) {
        if (hasAny(m, "22b", "s209", "s208", "s207", "s206", "s204", "s203", "s202", "type ra")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "wrx sti", "sti", "svx", "brat")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "wrx", "brz", "legacy gt", "spec b", "baja", "xt")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateMitsubishiRarity(String m) {
        if (hasAny(m, "tommi makinen", "pajero evolution", "final edition")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "evolution", "evo", "vr 4", "vr4", "gto",
                "eclipse gsx", "eclipse gst", "starion", "fto")) {
            return CarRarity.EPIC;
        }
        if ((hasAny(m, "eclipse") && !hasAny(m, "eclipse cross"))
                || hasAny(m, "3000gt", "ralliart", "delica")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateTeslaRarity(String m) {
        if (hasAny(m, "roadster", "cybertruck", "cyberbeast")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "plaid")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "model s", "model x")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateVolkswagenRarity(String m) {
        if (hasAny(m, "xl1", "beetle rsi", "w12")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "r32", "corrado vr6", "karmann ghia", "scirocco r",
                "phaeton", "thing", "181", "type 2", "samba", "westfalia", "sp2",
                "golf rallye", "golf country")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "golf r", "gti", "gli", "scirocco", "corrado",
                "id buzz", "arteon r", "beetle", "eos", "vr6",
                "polo r", "t roc r", "tiguan r", "touareg r")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateHyundaiRarity(String m) {
        if (hasAny(m, "ioniq 5 n", "elantra n", "veloster n", "i30 n", "kona n", "i20 n", "avante n")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "ioniq 5", "ioniq 6", "ioniq 9", "veloster turbo", "genesis coupe", "tiburon")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateKiaRarity(String m) {
        if (hasAny(m, "ev6 gt", "stinger gt")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "stinger", "ev6", "ev9", "k5 gt", "forte gt", "ceed gt", "proceed gt")) {
            return CarRarity.RARE;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateCadillacRarity(String m) {
        if (hasAny(m, "celestiq", "eldorado biarritz", "sixteen", "v16", "v 16",
                "blackwing", "cts v", "ats v", "sts v", "xlr v", "escalade v")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "escalade", "ct4 v", "ct5 v", "ct6 v", "xlr", "elr", "allante")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateLincolnRarity(String m) {
        if (hasAny(m, "blackwood", "mark lt", "mark ii", "navigator")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateInfinitiRarity(String m) {
        if (hasAny(m, "red sport", "eau rouge", "qx80", "fx50", "m56")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    private static CarRarity calculateVolvoRarity(String m) {
        if (hasAny(m, "polestar engineered", "850 r", "t 5r", "t5r",
                "v70 r", "v70r", "s60 r", "s60r", "p1800", "1800es", "c30 polestar")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "c70", "c30", "240", "242", "740", "940", "s90", "v90", "xc90", "ex90")) {
            return CarRarity.RARE;
        }
        return CarRarity.UNCOMMON;
    }

    private static CarRarity calculateMiniRarity(String m) {
        if (hasAny(m, "jcw gp", "works gp", "cooper gp", "gp1", "gp2", "gp3")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "john cooper works", "jcw")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "cooper s", "cooper se", "roadster", "coupe")) {
            return CarRarity.RARE;
        }
        return CarRarity.UNCOMMON;
    }

    private static CarRarity calculateJeepRarity(String m) {
        if (hasAny(m, "trackhawk", "392", "srt", "srt8", "srt 8")) {
            return CarRarity.EPIC;
        }
        if (hasAny(m, "wrangler", "gladiator", "grand wagoneer", "wagoneer s")) {
            return CarRarity.RARE;
        }
        if (hasAny(m, "grand cherokee", "wagoneer")) {
            return CarRarity.UNCOMMON;
        }
        return CarRarity.COMMON;
    }

    private static CarRarity calculateLanciaRarity(String m) {
        if (hasAny(m, "stratos", "037")) {
            return CarRarity.MYTHIC;
        }
        if (hasAny(m, "integrale", "delta hf", "evo ii")) {
            return CarRarity.LEGENDARY;
        }
        if (hasAny(m, "fulvia", "montecarlo", "beta", "aurelia", "flaminia", "8 32", "gamma", "appia")) {
            return CarRarity.EPIC;
        }
        return CarRarity.UNCOMMON;
    }

    private static CarRarity calculateAbarthRarity(String m) {
        if (hasAny(m, "biposto", "tributo ferrari", "695 tributo", "750", "1000")) {
            return CarRarity.EPIC;
        }
        return CarRarity.RARE;
    }

    // ----------------------------------------------------------------------
    // Normalization & matching helpers
    // ----------------------------------------------------------------------

    private static String normalize(String input) {
        if (input == null) return "";
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        String noDiacritics = DIACRITICS_PATTERN.matcher(decomposed).replaceAll("");
        String lower = noDiacritics.toLowerCase(Locale.ROOT);
        return NON_ALNUM_PATTERN.matcher(lower).replaceAll(" ").trim();
    }

    private static String pad(String normalized) {
        return normalized.isEmpty() ? "" : " " + normalized + " ";
    }

    private static String stripAppearancePackages(String paddedModel) {
        if (paddedModel.isEmpty()) return "";
        String result = paddedModel;
        for (String pkg : APPEARANCE_PACKAGES) {
            String token = " " + pkg + " ";
            while (result.contains(token)) {
                result = result.replace(token, " ");
            }
        }
        return result;
    }

    private static boolean isMake(String paddedMake, String... aliases) {
        for (String alias : aliases) {
            if (paddedMake.contains(" " + alias + " ")) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAny(String paddedText, String... phrases) {
        if (paddedText.isEmpty()) return false;
        for (String phrase : phrases) {
            if (paddedText.contains(" " + phrase + " ")) {
                return true;
            }
        }
        return false;
    }
}
