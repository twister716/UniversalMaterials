package io.github.twister716.unimats.api.material;

/**
 * A Mekanism infuse type made from a material.
 *
 * @param enrichedTemplate the Mekanism material whose enriched item texture is recolored, e.g. "tin"
 * @param color            the color of the infuse type and the enriched item
 */
public record Infusion(String enrichedTemplate, int color) {
}
