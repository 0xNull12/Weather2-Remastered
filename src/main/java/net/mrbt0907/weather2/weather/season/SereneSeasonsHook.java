package net.mrbt0907.weather2.weather.season;

import net.minecraft.world.World;
import net.mrbt0907.weather2.weather.SeasonManager;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.config.SeasonsConfig;

public final class SereneSeasonsHook {
	private SereneSeasonsHook() {}
	public static int getSeason(World world) {
		ISeasonState state = SeasonHelper.getSeasonState(world);
		if(state == null) return SeasonManager.NONE;
		Season season = state.getSeason();
		if(season == null) return SeasonManager.NONE;
		switch(season) {
			case SPRING:
                return SeasonManager.SPRING;
            case SUMMER:
                return SeasonManager.SUMMER;
            case AUTUMN:
                return SeasonManager.AUTUMN;
            case WINTER:
                return SeasonManager.WINTER;
			default: return SeasonManager.NONE;
		}
	}

	public static boolean isDimensionWhitelisted(int dimension) {
		return SeasonsConfig.isDimensionWhitelisted(dimension);
	}
}