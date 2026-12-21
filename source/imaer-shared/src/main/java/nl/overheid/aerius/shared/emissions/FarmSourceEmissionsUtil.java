/*
 * Copyright (c) Contributors to the project
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see http://www.gnu.org/licenses/.
 */
package nl.overheid.aerius.shared.emissions;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import nl.overheid.aerius.shared.domain.Substance;

/**
 * Calculates emissions from farm emission factors and activity quantities.
 */
public final class FarmSourceEmissionsUtil {

  private static final BigDecimal MINIMUM_SCRUBBER_FACTOR_FRACTION = BigDecimal.valueOf(0.3);

  public record ActivityQuantities(Number numberOfAnimals, Number numberOfDays, Number numberOfApplications,
      Double metersCubed, Double tonnes, Double metersSquared) {}

  private FarmSourceEmissionsUtil() {}

  /**
   * Calculates an emission preview, or returns null when the factor or a required quantity is missing.
   */
  public static BigDecimal calculateEmission(final Double emissionFactor, final FarmEmissionFactorType emissionFactorType,
      final ActivityQuantities activity) {
    if (emissionFactor == null || emissionFactorType == null) {
      return null;
    }
    final BigDecimal quantity = quantity(emissionFactorType, activity);
    return quantity == null ? null : BigDecimal.valueOf(emissionFactor).multiply(quantity);
  }

  public static BigDecimal calculateAnimalHousingEmission(final double emissionFactor, final FarmEmissionFactorType emissionFactorType,
      final int numberOfAnimals, final Integer numberOfDays) {
    final FarmEmissionFactorType housingFactorType = emissionFactorType == FarmEmissionFactorType.PER_ANIMAL_PER_DAY
        ? FarmEmissionFactorType.PER_ANIMAL_PER_DAY
        : FarmEmissionFactorType.PER_ANIMAL_PER_YEAR;
    final ActivityQuantities quantities = new ActivityQuantities(numberOfAnimals, numberOfDays, null, null, null, null);
    return Objects.requireNonNull(calculateEmission(emissionFactor, housingFactorType, quantities));
  }

  /**
   * Applies the minimum ammonia factor for housing with an additional air scrubber.
   */
  public static double constrainAmmoniaFactor(final double housingFactor, final double basicHousingFactor) {
    final BigDecimal minimumFactor = BigDecimal.valueOf(basicHousingFactor).multiply(MINIMUM_SCRUBBER_FACTOR_FRACTION);
    return Math.max(housingFactor, minimumFactor.doubleValue());
  }

  public static BigDecimal applyReduction(final BigDecimal emission, final double reductionFraction) {
    return emission.multiply(BigDecimal.ONE.subtract(BigDecimal.valueOf(reductionFraction)));
  }

  static Map<Substance, BigDecimal> calculate(final IsFarmEmissionFactorTypeObject object, final Map<Substance, Double> emissionFactors,
      final FarmEmissionFactorType emissionFactorType) {
    final Map<Substance, BigDecimal> emissions = new EnumMap<>(Substance.class);
    if (!emissionFactors.isEmpty()) {
      final ActivityQuantities activity = new ActivityQuantities(object.getNumberOfAnimals(), object.getNumberOfDays(),
          object.getNumberOfApplications(), object.getMetersCubed(), object.getTonnes(), object.getMetersSquared());
      final BigDecimal quantity = Objects.requireNonNull(quantity(emissionFactorType, activity));
      emissionFactors.forEach((substance, factor) -> emissions.put(substance, BigDecimal.valueOf(factor).multiply(quantity)));
    }
    return emissions;
  }

  private static BigDecimal quantity(final FarmEmissionFactorType emissionFactorType, final ActivityQuantities activity) {
    return switch (emissionFactorType) {
      case PER_YEAR -> BigDecimal.ONE;
      case PER_ANIMAL_PER_DAY -> multiply(activity.numberOfAnimals(), activity.numberOfDays());
      case PER_ANIMAL_PER_YEAR -> decimal(activity.numberOfAnimals());
      case PER_METERS_CUBED_PER_APPLICATION -> multiply(activity.metersCubed(), activity.numberOfApplications());
      case PER_TONNES_PER_APPLICATION -> multiply(activity.tonnes(), activity.numberOfApplications());
      case PER_TONNES_PER_YEAR -> decimal(activity.tonnes());
      case PER_METERS_SQUARED_PER_YEAR -> decimal(activity.metersSquared());
      case PER_METERS_SQUARED_PER_DAY -> multiply(activity.metersSquared(), activity.numberOfDays());
    };
  }

  private static BigDecimal multiply(final Number first, final Number second) {
    return first == null || second == null ? null : decimal(first).multiply(decimal(second));
  }

  private static BigDecimal decimal(final Number value) {
    if (value instanceof Integer integer) {
      return BigDecimal.valueOf(integer.longValue());
    }
    return value == null ? null : BigDecimal.valueOf(value.doubleValue());
  }
}
