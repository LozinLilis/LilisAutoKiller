package org.lozin.tool.file;

import org.lozin.lilisautokiller.Main;

import java.io.File;

/**
 * 资源自动保存类
 */
public class ResSaver {
	public static void save (String path, boolean b) {
		File f = new File(Main.i.getDataFolder(), path);
		if ( ! f.exists() || (f.exists() && f.length() == 0) ) {
			Main.i.saveResource(path, true);
			return;
		}
		if ( ! b && f.exists() ) return;
		Main.i.saveResource(path, b);
	}
}
