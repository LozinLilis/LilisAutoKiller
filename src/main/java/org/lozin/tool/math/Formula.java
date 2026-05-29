package org.lozin.tool.math;

import me.clip.placeholderapi.PlaceholderAPI;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.bukkit.entity.Player;
import org.lozin.lilisautokiller.Main;
import org.lozin.lilislib.tool.string.Regex;

public class Formula {
	public static double get (Player p, String formula) {
		return preciseDouble(step2(replacePapiVariables(p, formula)), 1);
	}
	
	public static Double preciseDouble (double n, int precision) {
		return Regex.preciseDouble(Main.i, n, precision);
	}
	
	private static double step2 (String formula) {
		formula = formula.replaceAll("random\\(\\)", Math.random() + "");
		ExpressionBuilder eb = new ExpressionBuilder(formula);
		Expression e = eb.build();
		return e.evaluate();
	}
	
	private static String replacePapiVariables (Player p, String formula) {
		return PlaceholderAPI.setPlaceholders(p, formula);
	}
	
	public static Number precise (double n, int precision) {
		return Regex.precise(Main.i, n, precision);
	}
	
	public static Integer preciseInt (double n) {
		return Regex.preciseInt(Main.i, n);
	}
}
