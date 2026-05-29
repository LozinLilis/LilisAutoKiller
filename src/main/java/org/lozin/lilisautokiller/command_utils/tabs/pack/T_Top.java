package org.lozin.lilisautokiller.command_utils.tabs.pack;

import org.lozin.lilislib.tool.string.TabUtil;

import java.util.ArrayList;
import java.util.List;

public class T_Top {
	public static boolean can (String[] a) {
		return a.length == 1;
	}
	
	public static List<String> get (String[] a) {
		List<String> l = new ArrayList<>();
		l.add("toggle");
		l.add("reload");
		return TabUtil.getCompleted(a[0], l);
	}
}
