package org.lozin.lilisautokiller.enums;

import lombok.Getter;
import org.lozin.tool.file.ResSaver;

/**
 * 默认文件枚举
 */
@Getter
public enum DF {
	config("config.yml", false),
	lang("lang.yml", false),
	;
	private final String path;
	private final boolean replace;
	
	DF (String path, boolean replace) {
		this.path = path;
		this.replace = replace;
	}
	
	public static void saveAll () {
		for ( DF file : DF.values() ) {
			file.save();
		}
	}
	
	public void save () {
		ResSaver.save(this.path, this.replace);
	}
}
