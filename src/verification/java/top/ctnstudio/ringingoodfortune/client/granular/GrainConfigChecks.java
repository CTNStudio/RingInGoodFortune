package top.ctnstudio.ringingoodfortune.client.granular;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;

import java.io.IOException;
import java.nio.file.Files;

public final class GrainConfigChecks {
	public static void main(String[] args) throws IOException {
		var defaults = GrainOptions.DEFAULT;
		if (defaults.limit() != 131072 || defaults.distance() != 32 || !defaults.enabled() || !defaults.adaptive) {
			throw new AssertionError("Wrong defaults");
		}
		for (int detail = 1; detail <= 8; detail++) {
			var options = new GrainOptions(detail, true, 0, 0, true);
			if (options.enabled() != (detail > 1) || options.distance() != 8 * detail
					|| options.limit() != (detail == 8 ? 1572864 : 8192 << detail)) throw new AssertionError("Preset " + detail);
		}
		var path = Files.createTempFile("grain-options-", ".toml");
		try {
			try (var file = CommentedFileConfig.builder(path).sync().build()) {
				file.load();
				GrainConfig.SPEC.correct(file);
				GrainConfig.SPEC.setConfig(file);
				var custom = new GrainOptions(7, false, 262144, 48, false);
				GrainConfig.save(custom);
				if (GrainConfig.current().enabled() || GrainConfig.current().distance() != 48) throw new AssertionError("Not applied");
				try (var disk = CommentedFileConfig.builder(path).sync().build()) {
					disk.load();
					if (!GrainConfig.SPEC.isCorrect(disk) || disk.getInt("granular.detail") != 7
							|| disk.getInt("granular.range") != 48 || disk.getInt("granular.budget") != 262144
							|| !Boolean.FALSE.equals(disk.get("granular.gpu")) || !Boolean.FALSE.equals(disk.get("granular.adaptive"))) {
						throw new AssertionError("Saved file did not match");
					}
					GrainConfig.save(defaults);
					disk.load();
					if (disk.getInt("granular.detail") != 4 || disk.getInt("granular.range") != 0 || disk.getInt("granular.budget") != 0
							|| !Boolean.TRUE.equals(disk.get("granular.gpu")) || !Boolean.TRUE.equals(disk.get("granular.adaptive"))) {
						throw new AssertionError("Reset did not persist");
					}
				}
			}
		} finally {
			Files.deleteIfExists(path);
		}
		System.out.println("Grain settings: 8 presets, live apply, TOML readback and reset passed");
	}
}
