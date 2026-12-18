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
package nl.overheid.aerius.gml.v6_0.source.farmland;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import nl.overheid.aerius.gml.base.source.farmland.IsGmlSpecifiedFarmlandActivity;
import nl.overheid.aerius.gml.v6_0.base.CalculatorSchema;
import nl.overheid.aerius.gml.v6_0.source.EmissionProperty;

@XmlRootElement(name = "CustomFactorsFarmlandActivity", namespace = CalculatorSchema.NAMESPACE)
@XmlType(name = "CustomFactorsFarmlandActivityType", namespace = CalculatorSchema.NAMESPACE,
    propOrder = {"numberOfAnimals", "numberOfDays", "tonnes", "metersCubed", "numberOfApplications",
        "description", "animalCode", "emissionFactorType", "emissionFactors"})
public class SpecifiedFarmlandActivity extends AbstractFarmlandActivity implements IsGmlSpecifiedFarmlandActivity {
  private String description;
  private String animalCode;
  private String emissionFactorType;
  private List<EmissionProperty> emissionFactors = new ArrayList<>();
  private Integer numberOfAnimals;
  private Integer numberOfDays;
  private Double tonnes;
  private Double metersCubed;
  private Integer numberOfApplications;

  @Override
  @XmlElement(name = "description", namespace = CalculatorSchema.NAMESPACE)
  public String getDescription() {
    return description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  @Override
  @XmlElement(name = "animalType", namespace = CalculatorSchema.NAMESPACE)
  public String getAnimalCode() {
    return animalCode;
  }

  public void setAnimalCode(final String animalCode) {
    this.animalCode = animalCode;
  }

  @Override
  @XmlElement(name = "emissionFactorType", namespace = CalculatorSchema.NAMESPACE)
  public String getEmissionFactorType() {
    return emissionFactorType;
  }

  public void setEmissionFactorType(final String emissionFactorType) {
    this.emissionFactorType = emissionFactorType;
  }

  @Override
  @XmlElement(name = "emissionFactor", namespace = CalculatorSchema.NAMESPACE)
  public List<EmissionProperty> getEmissionFactors() {
    return emissionFactors;
  }

  public void setEmissionFactors(final List<EmissionProperty> emissionFactors) {
    this.emissionFactors = emissionFactors;
  }

  @Override
  @XmlElement(name = "numberOfAnimals", namespace = CalculatorSchema.NAMESPACE)
  public Integer getNumberOfAnimals() {
    return numberOfAnimals;
  }

  public void setNumberOfAnimals(final Integer numberOfAnimals) {
    this.numberOfAnimals = numberOfAnimals;
  }

  @Override
  @XmlElement(name = "numberOfDays", namespace = CalculatorSchema.NAMESPACE)
  public Integer getNumberOfDays() {
    return numberOfDays;
  }

  public void setNumberOfDays(final Integer numberOfDays) {
    this.numberOfDays = numberOfDays;
  }

  @Override
  @XmlElement(name = "tonnes", namespace = CalculatorSchema.NAMESPACE)
  public Double getTonnes() {
    return tonnes;
  }

  public void setTonnes(final Double tonnes) {
    this.tonnes = tonnes;
  }

  @Override
  @XmlElement(name = "metersCubed", namespace = CalculatorSchema.NAMESPACE)
  public Double getMetersCubed() {
    return metersCubed;
  }

  public void setMetersCubed(final Double metersCubed) {
    this.metersCubed = metersCubed;
  }

  @Override
  @XmlElement(name = "numberOfApplications", namespace = CalculatorSchema.NAMESPACE)
  public Integer getNumberOfApplications() {
    return numberOfApplications;
  }

  public void setNumberOfApplications(final Integer numberOfApplications) {
    this.numberOfApplications = numberOfApplications;
  }
}
