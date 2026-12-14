package top.ctnstudio.ringingoodfortune.server.firecracker;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.jar.JarFile;

final class MixinChecks {
	private final List<String> failures = new ArrayList<>();

	static void run(String releasePath) throws IOException {
		MixinChecks checks = new MixinChecks();
		try (JarFile release = new JarFile(releasePath)) {
			JsonObject config = json(release, "ring_in_good_fortune.mixins.json");
			if (!config.has("refmap")) throw new AssertionError("Missing refmap in release Mixin config: " + releasePath);
			JsonObject mappings = json(release, config.get("refmap").getAsString()).getAsJsonObject("mappings");
			String prefix = config.get("package").getAsString() + ".";
			for (String side : List.of("mixins", "client")) {
				for (var entry : config.getAsJsonArray(side)) {
					ClassNode mixin = readClass(prefix + entry.getAsString());
					checks.checkMixin(mixin);
					checks.checkRelease(release, mixin, mappings.getAsJsonObject(mixin.name));
				}
			}
		}
		if (!checks.failures.isEmpty()) {
			throw new AssertionError(String.join("\n", checks.failures));
		}
	}

	private static JsonObject json(JarFile release, String path) throws IOException {
		var entry = Objects.requireNonNull(release.getJarEntry(path), "Missing release resource: " + path);
		try (var reader = new InputStreamReader(release.getInputStream(entry), StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}

	private void checkRelease(JarFile release, ClassNode mixin, JsonObject mappings) throws IOException {
		if (mixin.invisibleAnnotations.stream().anyMatch(annotation -> annotation.desc.endsWith("/Mixin;")
				&& Boolean.FALSE.equals(value(annotation, "remap")))) return;
		ClassNode packaged = new ClassNode();
		try (var input = release.getInputStream(release.getJarEntry(mixin.name + ".class"))) {
			new ClassReader(input).accept(packaged, ClassReader.SKIP_CODE);
		}
		for (var field : packaged.fields) {
			if (field.visibleAnnotations != null && field.visibleAnnotations.stream().anyMatch(annotation -> annotation.desc.endsWith("/Shadow;"))
					&& !field.name.matches("f_\\d+_")) failures.add(mixin.name + " unmapped shadow: " + field.name);
		}
		for (MethodNode handler : packaged.methods) {
			if (handler.visibleAnnotations == null) continue;
			for (AnnotationNode annotation : handler.visibleAnnotations) {
				List<Object> references = new ArrayList<>(list(value(annotation, "method")));
				if (annotation.desc.endsWith("/Accessor;") || annotation.desc.endsWith("/Invoker;")) {
					references.add(value(annotation, "value"));
				}
				for (Object point : list(value(annotation, "at"))) {
					if (point instanceof AnnotationNode at && "INVOKE".equals(value(at, "value"))) {
						references.add(value(at, "target"));
					}
				}
				for (Object reference : references) {
					if (mappings == null || !mappings.has(reference.toString())
							|| !mappings.get(reference.toString()).getAsString().matches("(?:L[^;]+;)?[mf]_\\d+_.*")) {
						failures.add(mixin.name + " missing release mapping: " + reference);
					}
				}
			}
		}
	}

	private static InputStream resource(String name) {
		return MixinChecks.class.getClassLoader().getResourceAsStream(name);
	}

	private static ClassNode readClass(String name) throws IOException {
		try (InputStream input = resource(name.replace('.', '/') + ".class")) {
			if (input == null) throw new IOException("Missing class: " + name);
			ClassNode node = new ClassNode();
			new ClassReader(input).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
			return node;
		}
	}

	private void checkMixin(ClassNode mixin) throws IOException {
		boolean optional = mixin.invisibleAnnotations.stream().anyMatch(annotation -> annotation.desc.endsWith("/Pseudo;"));
		AnnotationNode binding = mixin.invisibleAnnotations.stream()
				.filter(annotation -> annotation.desc.endsWith("/Mixin;")).findFirst().orElseThrow();
		List<?> targets = list(value(binding, "value"));
		if (targets.isEmpty()) targets = list(value(binding, "targets"));
		for (Object entry : targets) {
			String name = entry instanceof Type type ? type.getClassName() : entry.toString();
			if (optional && MixinChecks.class.getClassLoader().getResource(name.replace('.', '/') + ".class") == null) {
				System.out.println("Optional mixin target not on verification classpath: " + name);
				continue;
			}
			ClassNode target = readClass(name);
			for (MethodNode handler : mixin.methods) {
				if (handler.visibleAnnotations == null) continue;
				for (AnnotationNode annotation : handler.visibleAnnotations) {
					if (annotation.desc.endsWith("/Accessor;")) {
						Object field = value(annotation, "value");
						if (field != null && target.fields.stream().noneMatch(candidate -> candidate.name.equals(field))) {
							failures.add(name + " missing field " + field);
						}
					}
					for (Object selector : list(value(annotation, "method"))) {
						checkSelector(target, handler, selector.toString(), annotation);
					}
				}
			}
		}
	}

	private void checkSelector(ClassNode target, MethodNode handler, String selector, AnnotationNode injection) {
		String label = target.name + "." + selector + " -> " + handler.name;
		List<MethodNode> matches = target.methods.stream()
				.filter(method -> selector.equals(method.name) || selector.equals(method.name + method.desc)).toList();
		if (matches.isEmpty()) {
			failures.add(label + ": no target method");
			return;
		}
		if (injection.desc.endsWith("/Inject;")) {
			int callback = handler.desc.indexOf("Lorg/spongepowered/asm/mixin/injection/callback/");
			if (callback > 1 && matches.stream().noneMatch(method -> method.desc.startsWith(handler.desc.substring(0, callback) + ")"))) {
				failures.add(label + ": callback parameters do not match");
			}
		}
		for (Object point : list(value(injection, "at"))) {
			if (!(point instanceof AnnotationNode at) || !"INVOKE".equals(value(at, "value"))) continue;
			Object expected = value(at, "target");
			boolean found = false;
			for (MethodNode method : matches) {
				for (var instruction : method.instructions) {
					if (instruction instanceof MethodInsnNode call && ("L" + call.owner + ";" + call.name + call.desc).equals(expected)) {
						found = true;
					}
				}
			}
			if (!found) failures.add(label + ": missing invocation " + expected);
		}
	}

	private static List<?> list(Object value) {
		if (value == null) return List.of();
		return value instanceof List<?> entries ? entries : List.of(value);
	}

	private static Object value(AnnotationNode annotation, String key) {
		if (annotation.values == null) return null;
		for (int index = 0; index < annotation.values.size(); index += 2) {
			if (annotation.values.get(index).equals(key)) return annotation.values.get(index + 1);
		}
		return null;
	}
}
