package net.mrbt0907.weather2.config;

import java.io.File;

import net.mrbt0907.configex.api.ConfigAnnotations.*;
import net.mrbt0907.configex.api.IConfigEX;
import net.mrbt0907.weather2.Weather2;
import net.mrbt0907.weather2.weather.SeasonManager;

public class ConfigSeason implements IConfigEX
{
	// Clock
	@Enforce
	@Comment("Master switch for the seasonal weather system")
	public static boolean enable_seasonal_compat = true;
	@Enforce
	@Comment("Where the season comes from.\n internal = Weather2 clock, based on world time, configured below\n serene = follows Serene Seasons when installed, if not installed, uses the internal settings")
	public static String season_source = "internal";
	@Enforce
	@IntegerRange(min=1, max=4)
	@Comment("Season the world starts in. 1 = Spring, 2 = Summer, 3 = Autumn, 4 = Winter\nInternal clock only")
	public static int season_start = 1;
	@Enforce
	@IntegerRange(min=1, max=365)
	@Comment("Days per season. A full year is four times this value.\nInternal clock only")
	public static int season_length = 4;
	@Enforce
	@Comment("Only apply seasons in dimensions listed under Serene Seasons Whitelisted Dimensions.\nIgnored when season_source is internal")
	public static boolean respect_dimension_whitelist = true;
	@Enforce
	@Comment("Log the season and the active multipliers on every season change")
	public static boolean log_season_changes = true;

	// Cold seasons
	@Enforce
	@Comment("Shift temperature down in winter so storms precipitate as snow instead of rain")
	public static boolean enable_winter_cold = true;
	@Enforce
	@DoubleRange(min=-3.0D, max=0.0D)
	@Comment("Temperature deviation applied in the middle of winter.\n-0.8 turns the plains and taiga into snow, the desert and jungle are excluded by the biome filter specified below")
	public static double winter_temperature_offset = -0.8D;
	@Enforce
	@DoubleRange(min=0.0D, max=1.0D)
	@Comment("Fraction of the winter offset applied during autumn and spring.\n0.0 makes winter the only cold season")
	public static double shoulder_offset_fraction = 0.25D;
	@Enforce
	@DoubleRange(min=-1.0D, max=3.0D)
	@Comment("Biomes with a default temperature at or below this value receive the cold offset.\n0.8 covers plains, forest, swamp, taiga and extreme hills. Lower it to 0.4 to exclude ocean and river")
	public static double cold_biome_max_temperature = 0.8D;

	//Storm type
	@Enforce
	@Comment("Keep spring storms on land instead of converting them to tropical cyclones over ocean")
	public static boolean enable_seasonal_storm_type = true;

	//tornado and hurricane categorie
	@Enforce
	@Comment("Scale the F0-F5 and C0-C5 category chances by the current season.\nAffects how strong a storm can get, not how often storms spawn")
	public static boolean enable_seasonal_stages = true;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Category chance multiplier during spring")
	public static double stage_spring_multiplier = 1.5D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Category chance multiplier during summer")
	public static double stage_summer_multiplier = 1.1D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Category chance multiplier during autumn")
	public static double stage_autumn_multiplier = 0.8D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Category chance multiplier during winter")
	public static double stage_winter_multiplier = 0.3D;

	//Storm development
	@Enforce
	@Comment("Scale chance_for_thunderstorm and chance_for_supercell by the current season.\nA cloud that fails both rolls stays a rainstorm")
	public static boolean enable_seasonal_development = true;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm development multiplier during spring")
	public static double development_spring_multiplier = 1.3D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm development multiplier during summer")
	public static double development_summer_multiplier = 1.35D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm development multiplier during autumn")
	public static double development_autumn_multiplier = 0.95D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm development multiplier during winter")
	public static double development_winter_multiplier = 0.45D;

	// violent storms
	@Enforce
	@Comment("Scale chance_for_violent_storm by the current season. Also applies to storm revivals")
	public static boolean enable_seasonal_violent = true;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Violent storm chance multiplier during spring")
	public static double violent_spring_multiplier = 1.4D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Violent storm chance multiplier during summer")
	public static double violent_summer_multiplier = 1.2D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Violent storm chance multiplier during autumn")
	public static double violent_autumn_multiplier = 0.9D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Violent storm chance multiplier during winter")
	public static double violent_winter_multiplier = 0.35D;

	//hail
	@Enforce
	@Comment("Scale chance_for_hail by the current season")
	public static boolean enable_seasonal_hail = true;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Hail chance multiplier during spring")
	public static double hail_spring_multiplier = 1.25D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Hail chance multiplier during summer")
	public static double hail_summer_multiplier = 1.0D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Hail chance multiplier during autumn")
	public static double hail_autumn_multiplier = 0.8D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Hail chance multiplier during winter")
	public static double hail_winter_multiplier = 0.25D;

	//Storm frequency
	@Enforce
	@Comment("Scale the daily storm probability rolled from storm_spawn_chance min and max.\nThis is the only option here that changes how often storms appear")
	public static boolean enable_seasonal_frequency = true;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm frequency multiplier during spring")
	public static double frequency_spring_multiplier = 1.3D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm frequency multiplier during summer")
	public static double frequency_summer_multiplier = 1.25D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm frequency multiplier during autumn")
	public static double frequency_autumn_multiplier = 1.1D;
	@Enforce
	@DoubleRange(min=0.0D, max=10.0D)
	@Comment("Storm frequency multiplier during winter")
	public static double frequency_winter_multiplier = 0.6D;

	@Override
	public String getName()
	{
		return "Weather2 Remastered - Seasons";
	}

	@Override
	public String getSaveLocation() {
		return Weather2.MODID + File.separator + "ConfigSeason";
	}

	@Override
	public String getDescription() {
		return "Seasonal weather. Storm probabilities plus a winter temperature shift";
	}

	@Override
	public void onConfigChanged(Phase phase, int variables)
	{
		if(phase.equals(Phase.END)) {
			SeasonManager.refresh();
		}
	}

	@Override
	public void onValueChanged(String variable, Object oldValue, Object newValue) {

	}

}
