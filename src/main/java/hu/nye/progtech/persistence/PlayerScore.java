package hu.nye.progtech.persistence;

/**
 * Egy játékos nevét és az elért győzelmeinek számát tároló rekord.
 */
public record PlayerScore(String playerName, int wins) {
}
