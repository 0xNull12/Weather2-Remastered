package net.mrbt0907.weather2.weather;

import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.Loader;
import net.mrbt0907.weather2.Weather2;
import net.mrbt0907.weather2.config.ConfigSeason;
import net.mrbt0907.weather2.config.EZConfigParser;
import net.mrbt0907.weather2.weather.season.SereneSeasonsHook;

/**.
 * The season is determined once on the server based on the outside world and is reflected on the clients via PacketVanillaWeather,
 * since the storm phase lists and the stormChanceToday variable are global, rather than specific to each dimension
*/
public class SeasonManager {
	public static final int NONE = -1, SPRING = 0, SUMMER = 1, AUTUMN = 2, WINTER = 3;
	private static final long TICKS_PER_DAY = 24000L;
	private static Boolean sereneLoaded;
	private static boolean warnedMissing, disabled;
	private static int failures;
	private static volatile int season = NONE;
	private static volatile int clientSeason = NONE;
	private static float stageFactor = 1.0F, developmentFactor = 1.0F, violentFactor = 1.0F, hailFactor = 1.0F, frequencyFactor = 1.0F;
	private SeasonManager() {}
	public static boolean isSereneLoaded() {
		if(sereneLoaded == null) sereneLoaded = Loader.isModLoaded("sereneseasons");
		return sereneLoaded;
	}
	public static int getSeason() {
		return season;
	}
	public static int getSeason(World world) {
		return world != null && world.isRemote ? clientSeason : season;
	}

	public static void setClientSeason(int value) {
		clientSeason = value;
	}

	public static void resetClient() {
		clientSeason = NONE;
	}

	public static float getStageFactor() {
		return stageFactor;
	}

	public static float getDevelopmentFactor() {
		return developmentFactor;
	}

	public static float getViolentFactor() {
		return violentFactor;
	}

	public static float getHailFactor() {
		return hailFactor;
	}

	public static float getFrequencyFactor() {
		return frequencyFactor;
	}
	public static String getSeasonName() {
		switch(season) {
			case SPRING:
				return "Spring";
			case SUMMER:
				return "Summer";
			case AUTUMN:
				return "Autumn";
			case WINTER:
				return "Winter";
			default: return "None";
		}
	}

	public static String getSourceName()
	{
		if(!useSerene()) return "internal";
		return isSereneLoaded() && !disabled ? "serene" : "internal (serene unavailable)";
	}

	/**Server-only. Reads the world every 20 ticks and recalculates the factors when the season changes*/
	public static void tick(World overworld) {
		if(!ConfigSeason.enable_seasonal_compat) {
			if(season != NONE) reset();
			return;
		}
		int found = read(overworld);
		if(found == season) return;
		season = found;
		refresh();
		if(ConfigSeason.log_season_changes) {
			Weather2.info("Seasonal weather: " + getSeasonName() + " [" + getSourceName() + "] | stages x" + stageFactor + ", development x" + developmentFactor + ", violent x" + violentFactor + ", hail x" + hailFactor + ", frequency x" + frequencyFactor);
		}
	}

	/**Recalculate the cached factors based on the most recent known season*/
	public static void refresh() {
		stageFactor = developmentFactor = violentFactor = hailFactor = frequencyFactor = 1.0F;
		if(!ConfigSeason.enable_seasonal_compat || season == NONE) return;
		if(ConfigSeason.enable_seasonal_stages) {
			stageFactor = pick(ConfigSeason.stage_spring_multiplier, ConfigSeason.stage_summer_multiplier, ConfigSeason.stage_autumn_multiplier, ConfigSeason.stage_winter_multiplier);
		}
		if(ConfigSeason.enable_seasonal_development) {
			developmentFactor = pick(ConfigSeason.development_spring_multiplier, ConfigSeason.development_summer_multiplier, ConfigSeason.development_autumn_multiplier, ConfigSeason.development_winter_multiplier);
		}
		if(ConfigSeason.enable_seasonal_violent) {
			violentFactor = pick(ConfigSeason.violent_spring_multiplier, ConfigSeason.violent_summer_multiplier, ConfigSeason.violent_autumn_multiplier, 
				ConfigSeason.violent_winter_multiplier);
		}
		if(ConfigSeason.enable_seasonal_hail) {
			hailFactor = pick(ConfigSeason.hail_spring_multiplier, ConfigSeason.hail_summer_multiplier, ConfigSeason.hail_autumn_multiplier, 
				ConfigSeason.hail_winter_multiplier);
		}
		if(ConfigSeason.enable_seasonal_frequency) {
			frequencyFactor = pick(ConfigSeason.frequency_spring_multiplier, ConfigSeason.frequency_summer_multiplier, ConfigSeason.frequency_autumn_multiplier, 
				ConfigSeason.frequency_winter_multiplier);
		}
	}

	public static void reset() {
		season = NONE;
		clientSeason = NONE;
		refresh();
	}

	/**Temperature shift toward cooler temperatures for the current season, determined by the biome and the list of effect values specific to it*/
	public static float getTemperatureOffset(World world, Biome biome) {
		if(!ConfigSeason.enable_seasonal_compat || !ConfigSeason.enable_winter_cold) return 0.0F;
		if(world == null || biome == null) return 0.0F;
		if(biome.getDefaultTemperature() > ConfigSeason.cold_biome_max_temperature) return 0.0F;
		if(!EZConfigParser.isEffectsEnabled(world.provider.getDimension())) return 0.0F;
		int current = getSeason(world);
		double fraction;
		if(current == WINTER) {
			fraction = 1.0D;
		} else if(current == AUTUMN || current == SPRING) {
			fraction = ConfigSeason.shoulder_offset_fraction;
		} else return 0.0F;
		return (float)(ConfigSeason.winter_temperature_offset * fraction);
	}

	/**Spring keeps storms over land, so tornado season remains tornado season over the ocean */
	public static boolean allowCycloneConversion() {
		if(!ConfigSeason.enable_seasonal_compat || !ConfigSeason.enable_seasonal_storm_type) return true;
		return season != SPRING;
	}

	public static String describe(World world) {
		String head = "Season: " + getSeasonName() + " [" + getSourceName() + "]";
		if(world != null && !useSerene()) {
			int length = Math.max(1, ConfigSeason.season_length);
			long day = world.getTotalWorldTime() / TICKS_PER_DAY;
			head += " day " + (day % length + 1) + "/" + length;
		}
		return head + " | stages x" + stageFactor + ", development x" + developmentFactor + ", violent x" + violentFactor + ", hail x" + hailFactor + ", frequency x" + frequencyFactor;
	}

	private static int read(World world) {
		if(world == null) return NONE;
		if(useSerene()) {
			if(!isSereneLoaded()) {
				if(!warnedMissing) {
					warnedMissing = true;
					Weather2.info("season_source is serene but Serene Seasons is not installed. Using the internal clock.");
				}
				return derive(world);
			}
			if(disabled) return derive(world);
			try {
				if(ConfigSeason.respect_dimension_whitelist && !SereneSeasonsHook.isDimensionWhitelisted(world.provider.getDimension())) return NONE;
				return SereneSeasonsHook.getSeason(world);
			}
			catch(Throwable t) {
				if(++failures >= 5) {
					disabled = true;
					Weather2.info("Could not read the Serene Seasons api, falling back to the internal clock: " + t);
				}
				return derive(world);
			}
		}

		return derive(world);
	}

	/**It is derived from the total world time, so it is preserved when reloading
     * Neither sleep mode nor the /time command changes it, setting doDaylightCycle to false does not stop it either*/
	private static int derive(World world) {
		long days = world.getTotalWorldTime() / TICKS_PER_DAY;
		long length = Math.max(1, ConfigSeason.season_length);
		long start = Math.max(1, Math.min(4, ConfigSeason.season_start)) - 1;
		return (int)((days / length + start) % 4L);
	}

	private static boolean useSerene() {
		String source = ConfigSeason.season_source;
		if(source == null) return false;
		source = source.trim().toLowerCase();
		return source.equals("serene") || source.equals("sereneseasons");
	}

	private static float pick(double spring, double summer, double autumn, double winter) {
		double value;
		switch(season) {
			case SPRING:
				value = spring;
				break;
			case SUMMER:
				value = summer;
				break;
			case AUTUMN:
				value = autumn;
				break;
			case WINTER:
				value = winter;
				break;
			default: return 1.0F;
		}
		return (float)Math.max(0.0D, Math.min(10.0D, value));
	}
}