package org.lozin.lilisautokiller.events.pack.particle;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.lozin.lilisautokiller.Main;
import org.lozin.lilisautokiller.enums.DF;
import org.lozin.lilislib.tool.string.Logger;
import org.lozin.tool.yaml.Y;

import java.util.Random;

public class Beam {
	public static double halfLength = 1.5;
	public static int halfAmount = 5;
	public static String particleName;
	public static Particle particle;
	
	public static void init () {
		try {
			particleName = Y.getString(DF.config.getPath(), "杀戮.粒子.名称");
			particle = Particle.valueOf(particleName.toUpperCase());
		}
		catch ( Exception e ) {
			particleName = "END_ROD";
			particle = Particle.END_ROD;
			Logger.log(Main.i, "&c[ERROR] &f未找到粒子名称: &e" + particleName);
		}
	}
	
	/**
	 * 发射基于目标朝向+随机微调的粒子束（从目标眼睛指向玩家方向）
	 *
	 * @param target   目标生物（粒子起点为其眼睛位置）
	 * @param receiver 接收粒子的玩家（用于确定粒子束延伸方向）
	 */
	public static void send (LivingEntity target, Player receiver) {
		Location start = target.getLocation().add(0, target.getHeight() / 2, 0);
		Random random = new Random();
		int sign = random.nextBoolean() ? 1 : - 1;
		double targetYaw = (Math.random() * (1.2 - 0.8) + 0.8) * receiver.getLocation().getYaw() + 90;
		double targetPitch = Math.random() * (- 20 - (- 40)) + (- 40);
		//receiver.sendTitle("Yaw: " + targetYaw, "Pitch: " + targetPitch, 10, 20, 10);
		
		double yawRad = Math.toRadians(targetYaw);
		double pitchRad = Math.toRadians(targetPitch * sign);
		
		double x = - Math.sin(yawRad) * Math.cos(pitchRad);
		double y = - Math.sin(pitchRad);
		double z = Math.cos(yawRad) * Math.cos(pitchRad);
		Vector direction = new Vector(x, y, z).normalize();
		
		double interval = halfLength / (halfAmount > 1 ? halfAmount - 1 : 1);
		
		for ( int i = 0; i < halfAmount; i++ ) {
			Location particleLoc1 = start.clone().add(direction.clone().multiply(i * interval));
			Location particleLoc2 = start.clone().add(direction.clone().multiply(- i * interval));
			receiver.spawnParticle(particle, particleLoc1, 1, 0, 0, 0, 0);
			receiver.spawnParticle(particle, particleLoc2, 1, 0, 0, 0, 0);
		}
	}
}