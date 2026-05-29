package org.lozin.tool.yaml;

import org.lozin.lilisautokiller.Main;

public class Y {
	public static Object get (String relativePath, String path) {
		return org.lozin.lilislib.tool.yaml.YamlService.get(Main.i, relativePath, path);
	}
	
	public static String getString (String relativePath, String path) {
		return org.lozin.lilislib.tool.yaml.YamlService.getString(Main.i, relativePath, path);
	}
	
	public static Number getNumber (String relativePath, String path) {
		return org.lozin.lilislib.tool.yaml.YamlService.getNumber(Main.i, relativePath, path);
	}
	
	public static Boolean getBoolean (String relativePath, String path) {
		return org.lozin.lilislib.tool.yaml.YamlService.getBoolean(Main.i, relativePath, path);
	}
	
	public static Object getMap (String relativePath, String path) {
		return org.lozin.lilislib.tool.yaml.YamlService.getMap(Main.i, relativePath, path);
	}
	
	public static Object getList (String relativePath, String path) {
		return org.lozin.lilislib.tool.yaml.YamlService.getList(Main.i, relativePath, path);
	}
	
	public static void set (String relativePath, String path, Object value) {
		org.lozin.lilislib.tool.yaml.YamlService.set(Main.i, relativePath, path, value);
	}
}
