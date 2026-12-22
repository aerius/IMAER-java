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
package nl.overheid.aerius.validation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import nl.overheid.aerius.shared.domain.Substance;
import nl.overheid.aerius.shared.domain.v2.source.FarmlandEmissionSource;
import nl.overheid.aerius.shared.domain.v2.source.farmland.AbstractFarmlandActivity;
import nl.overheid.aerius.shared.domain.v2.source.farmland.CustomFarmlandActivity;
import nl.overheid.aerius.shared.domain.v2.source.farmland.StandardFarmlandActivity;
import nl.overheid.aerius.shared.domain.v2.source.farmland.SpecifiedFarmlandActivity;
import nl.overheid.aerius.shared.emissions.FarmEmissionFactorType;
import nl.overheid.aerius.shared.exception.AeriusException;
import nl.overheid.aerius.shared.exception.ImaerExceptionReason;

@ExtendWith(MockitoExtension.class)
class FarmlandValidatorTest {

  private static final String SOURCE_ID = "OurSourceId";

  @Mock FarmlandValidationHelper validationHelper;

  @Test
  void testValidCustom() {
    final FarmlandEmissionSource source = constructSource();
    final AbstractFarmlandActivity subSource = new CustomFarmlandActivity();
    final String activityCode = "SomeActivityCode";
    mockActivityCategory(activityCode);
    subSource.setActivityCode(activityCode);
    source.getSubSources().add(subSource);

    final List<AeriusException> errors = new ArrayList<>();
    final List<AeriusException> warnings = new ArrayList<>();
    final FarmlandValidator validator = new FarmlandValidator(errors, warnings, validationHelper);

    final boolean valid = validator.validate(source);

    assertTrue(valid, "Valid test case");
    assertEquals(List.of(), errors, "No errors");
    assertEquals(List.of(), warnings, "No warnings");
  }

  @Test
  void testInvalidActivityCode() {
    final FarmlandEmissionSource source = constructSource();
    final AbstractFarmlandActivity subSource = new CustomFarmlandActivity();
    final String activityCode = "SomeActivityCode";
    subSource.setActivityCode(activityCode);
    source.getSubSources().add(subSource);

    final List<AeriusException> errors = new ArrayList<>();
    final List<AeriusException> warnings = new ArrayList<>();
    final FarmlandValidator validator = new FarmlandValidator(errors, warnings, validationHelper);

    final boolean valid = validator.validate(source);

    assertFalse(valid, "Invalid test case");
    assertEquals(1, errors.size(), "Number of errors");
    assertEquals(ImaerExceptionReason.GML_UNKNOWN_FARMLAND_ACTIVITY_CODE, errors.get(0).getReason(), "Error reason");
    assertArrayEquals(new Object[] {
        SOURCE_ID, activityCode
    }, errors.get(0).getArgs(), "Arguments");
    assertEquals(List.of(), warnings, "No warnings");
  }

  @Test
  void testValidStandardActivityFull() {
    final FarmlandEmissionSource source = constructSource();
    final StandardFarmlandActivity subSource = new StandardFarmlandActivity();
    final String activityCode = "SomeActivityCode";
    final String standardActivityCode = "SomethingStandard";
    mockActivityCategory(activityCode);
    mockStandardActivityCategory(standardActivityCode, FarmEmissionFactorType.PER_ANIMAL_PER_DAY);
    subSource.setActivityCode(activityCode);
    subSource.setFarmSourceCategoryCode(standardActivityCode);
    subSource.setNumberOfAnimals(1000);
    subSource.setNumberOfDays(150);

    source.getSubSources().add(subSource);

    final List<AeriusException> errors = new ArrayList<>();
    final List<AeriusException> warnings = new ArrayList<>();
    final FarmlandValidator validator = new FarmlandValidator(errors, warnings, validationHelper);

    final boolean valid = validator.validate(source);

    assertTrue(valid, "Valid test case");
    assertEquals(List.of(), errors, "No errors");
    assertEquals(List.of(), warnings, "No warnings");
  }

  @Test
  void testInvalidStandardActivityCode() {
    final FarmlandEmissionSource source = constructSource();
    final StandardFarmlandActivity subSource = new StandardFarmlandActivity();
    final String activityCode = "SomeActivityCode";
    final String standardActivityCode = "SomethingStandard";
    mockActivityCategory(activityCode);
    subSource.setActivityCode(activityCode);
    subSource.setFarmSourceCategoryCode(standardActivityCode);
    subSource.setNumberOfAnimals(1000);
    subSource.setNumberOfDays(150);

    source.getSubSources().add(subSource);

    final List<AeriusException> errors = new ArrayList<>();
    final List<AeriusException> warnings = new ArrayList<>();
    final FarmlandValidator validator = new FarmlandValidator(errors, warnings, validationHelper);

    final boolean valid = validator.validate(source);

    assertFalse(valid, "Invalid test case");
    assertEquals(1, errors.size(), "Number of errors");
    assertEquals(ImaerExceptionReason.GML_UNKNOWN_FARMLAND_ACTIVITY_CODE, errors.get(0).getReason(), "Error reason");
    assertArrayEquals(new Object[] {
        SOURCE_ID, standardActivityCode
    }, errors.get(0).getArgs(), "Arguments");
    assertEquals(List.of(), warnings, "No warnings");
  }

  @Test
  void testStandardMissingAnimals() {
    final FarmlandEmissionSource source = constructSource();
    final StandardFarmlandActivity subSource = new StandardFarmlandActivity();
    final String activityCode = "SomeActivityCode";
    final String standardActivityCode = "SomethingStandard";
    mockActivityCategory(activityCode);
    mockStandardActivityCategory(standardActivityCode, FarmEmissionFactorType.PER_ANIMAL_PER_DAY);
    subSource.setActivityCode(activityCode);
    subSource.setFarmSourceCategoryCode(standardActivityCode);
    subSource.setNumberOfDays(150);

    source.getSubSources().add(subSource);

    final List<AeriusException> errors = new ArrayList<>();
    final List<AeriusException> warnings = new ArrayList<>();
    final FarmlandValidator validator = new FarmlandValidator(errors, warnings, validationHelper);

    final boolean valid = validator.validate(source);

    assertFalse(valid, "Invalid test case");
    assertEquals(1, errors.size(), "Number of errors");
    assertEquals(ImaerExceptionReason.MISSING_NUMBER_OF_ANIMALS, errors.get(0).getReason(), "Error reason");
    assertArrayEquals(new Object[] {
        SOURCE_ID
    }, errors.get(0).getArgs(), "Arguments");
    assertEquals(List.of(), warnings, "No warnings");
  }

  @Test
  void testStandardMissingDays() {
    final FarmlandEmissionSource source = constructSource();
    final StandardFarmlandActivity subSource = new StandardFarmlandActivity();
    final String activityCode = "SomeActivityCode";
    final String standardActivityCode = "SomethingStandard";
    mockActivityCategory(activityCode);
    mockStandardActivityCategory(standardActivityCode, FarmEmissionFactorType.PER_ANIMAL_PER_DAY);
    subSource.setActivityCode(activityCode);
    subSource.setFarmSourceCategoryCode(standardActivityCode);
    subSource.setNumberOfAnimals(1000);

    source.getSubSources().add(subSource);

    final List<AeriusException> errors = new ArrayList<>();
    final List<AeriusException> warnings = new ArrayList<>();
    final FarmlandValidator validator = new FarmlandValidator(errors, warnings, validationHelper);

    final boolean valid = validator.validate(source);

    assertFalse(valid, "Invalid test case");
    assertEquals(1, errors.size(), "Number of errors");
    assertEquals(ImaerExceptionReason.MISSING_NUMBER_OF_DAYS, errors.get(0).getReason(), "Error reason");
    assertArrayEquals(new Object[] {
        SOURCE_ID
    }, errors.get(0).getArgs(), "Arguments");
    assertEquals(List.of(), warnings, "No warnings");
  }

  @Test
  void testSpecifiedActivityRequiresQuantitiesAndFactors() {
    final FarmlandEmissionSource source = constructSource();
    final SpecifiedFarmlandActivity activity = new SpecifiedFarmlandActivity();
    activity.setActivityCode("PASTURE");
    activity.setFarmEmissionFactorType(FarmEmissionFactorType.PER_ANIMAL_PER_DAY);
    source.getSubSources().add(activity);
    mockActivityCategory("PASTURE");
    final List<AeriusException> errors = new ArrayList<>();

    assertFalse(new FarmlandValidator(errors, new ArrayList<>(), validationHelper).validate(source));
    assertTrue(errors.stream().anyMatch(e -> e.getReason() == ImaerExceptionReason.MISSING_NUMBER_OF_ANIMALS));
    assertTrue(errors.stream().anyMatch(e -> e.getReason() == ImaerExceptionReason.MISSING_NUMBER_OF_DAYS));
    assertTrue(errors.stream().anyMatch(e -> e.getReason() == ImaerExceptionReason.GML_INCORRECT_CUSTOM_FACTORS));
  }

  @Test
  void testSpecifiedApplicationRequiresVolumeOrTonnesAndApplications() {
    mockActivityCategory("MANURE");
    for (final FarmEmissionFactorType type : List.of(FarmEmissionFactorType.PER_METERS_CUBED_PER_APPLICATION,
        FarmEmissionFactorType.PER_TONNES_PER_APPLICATION)) {
      final FarmlandEmissionSource source = constructSource();
      final SpecifiedFarmlandActivity activity = new SpecifiedFarmlandActivity();
      activity.setActivityCode("MANURE");
      activity.setFarmEmissionFactorType(type);
      activity.getEmissionFactors().put(Substance.NH3, 1.0);
      source.getSubSources().add(activity);
      final List<AeriusException> errors = new ArrayList<>();

      assertFalse(new FarmlandValidator(errors, new ArrayList<>(), validationHelper).validate(source));
      final ImaerExceptionReason missingQuantity = type == FarmEmissionFactorType.PER_METERS_CUBED_PER_APPLICATION
          ? ImaerExceptionReason.MISSING_METERS_CUBED : ImaerExceptionReason.MISSING_TONNES;
      assertTrue(errors.stream().anyMatch(e -> e.getReason() == missingQuantity));
      assertTrue(errors.stream().anyMatch(e -> e.getReason() == ImaerExceptionReason.MISSING_NUMBER_OF_APPLICATIONS));
    }
  }

  @Test
  void testSpecifiedActivityRejectsNegativeFactors() {
    final FarmlandEmissionSource source = constructSource();
    final SpecifiedFarmlandActivity activity = new SpecifiedFarmlandActivity();
    activity.setActivityCode("PASTURE");
    activity.setFarmEmissionFactorType(FarmEmissionFactorType.PER_ANIMAL_PER_YEAR);
    activity.setNumberOfAnimals(10);
    activity.getEmissionFactors().put(Substance.NH3, -1.0);
    source.getSubSources().add(activity);
    mockActivityCategory("PASTURE");
    final List<AeriusException> errors = new ArrayList<>();

    assertFalse(new FarmlandValidator(errors, new ArrayList<>(), validationHelper).validate(source));
    assertEquals(ImaerExceptionReason.GML_INCORRECT_CUSTOM_FACTORS, errors.get(0).getReason());
  }

  private FarmlandEmissionSource constructSource() {
    final FarmlandEmissionSource source = new FarmlandEmissionSource();
    source.setGmlId(SOURCE_ID);
    source.setLabel("Source label");
    return source;
  }

  private void mockActivityCategory(final String code) {
    when(validationHelper.isValidFarmlandActivityCode(code)).thenReturn(true);
  }

  private void mockStandardActivityCategory(final String code, final FarmEmissionFactorType emissionFactorType) {
    when(validationHelper.isValidFarmlandStandardActivityCode(code)).thenReturn(true);
    when(validationHelper.getFarmSourceEmissionFactorType(code)).thenReturn(emissionFactorType);
  }

}
