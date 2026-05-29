package org.lozin.lilisautokiller.events.pack.auto_task;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.lozin.lilisautokiller.Main;
import org.lozin.lilisautokiller.command_utils.commands.pack.C_ToggleKiller;
import org.lozin.lilisautokiller.enums.DF;
import org.lozin.lilisautokiller.events.pack.particle.Beam;
import org.lozin.lilisautokiller.player.PD;
import org.lozin.lilislib.tool.string.Logger;
import org.lozin.lilislib.tool.string.Mesa;
import org.lozin.tool.math.Formula;
import org.lozin.tool.yaml.Y;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class AKTask {
	private static final Map<UUID, AKTask> REG_TASK = new ConcurrentHashMap<>();
	
	// 基础配置区
	public static Long interval;
	public static String damageFormula;
	public static Double duration;
	public static Long delay;
	public static Double radius;
	public static Double height;
	public static Integer amount;
	public static Double fdUp;
	public static Double fdDown;
	public static Boolean showDamage;
	public static Double cooldown;
	public static Boolean showParticle;
	public static Boolean showSound;
	public static Boolean ignoreArmor;
	public static Boolean filterPlayers;
	public static Boolean attributePluginOnly;
	
	// 传入区
	private final Player player;
	@Getter
	private BukkitRunnable task;
	
	public AKTask (Player p) {
		player = p;
	}
	
	public static AKTask get (Player p) {
		if ( REG_TASK.containsKey(p.getUniqueId()) ) return REG_TASK.get(p.getUniqueId());
		AKTask at = new AKTask(p);
		REG_TASK.put(p.getUniqueId(), at);
		return REG_TASK.get(p.getUniqueId());
	}
	
	public AKTask init () {
		if ( task != null ) task.cancel();
		initMembers();
		task = new BukkitRunnable() {
			@Override
			public void run () {
				if ( ! player.isOnline() ) {
					unregister();
					return;
				}
				Location loc = player.getLocation().add(0, player.getHeight() / 2, 0);
				Collection<Entity> entities = player.getWorld().getNearbyEntities(loc, radius, height, radius)
						                              .stream().filter(e -> ! (e instanceof Item || e instanceof FallingBlock || e instanceof ExperienceOrb || e.equals(player) || e instanceof ArmorStand || e.isInvulnerable() || (e instanceof AbstractHorse && ((AbstractHorse) e).isTamed())))
						                              .collect(Collectors.toList());
				if ( filterPlayers )
					entities = entities.stream().filter(e -> ! (e instanceof Player)).collect(Collectors.toList());
				if ( entities.isEmpty() ) return;
				Collections.shuffle((List<?>) entities);
				if ( amount > 0 ) {
					for ( int i = 0; i < amount; i++ ) {
						LivingEntity le = (LivingEntity) entities.stream().findFirst().orElse(null);
						damage(le);
						entities.remove(le);
					}
				}
				else for ( Entity e : entities ) {
					damage((LivingEntity) e);
				}
			}
		};
		return this;
	}
	
	
	public static void initMembers () {
		try {
			interval = Main.i.getConfig().getLong("杀戮.间隔");
			damageFormula = Main.i.getConfig().getString("杀戮.伤害.公式");
			duration = Main.i.getConfig().getDouble("杀戮.持续时间");
			delay = Main.i.getConfig().getLong("杀戮.延迟");
			radius = Main.i.getConfig().getDouble("杀戮.范围.平面");
			height = Main.i.getConfig().getDouble("杀戮.范围.高度");
			amount = Main.i.getConfig().getInt("杀戮.数量");
			fdUp = Main.i.getConfig().getDouble("杀戮.伤害.浮动.上");
			fdDown = Main.i.getConfig().getDouble("杀戮.伤害.浮动.下");
			showDamage = Main.i.getConfig().getBoolean("杀戮.显示伤害");
			cooldown = Main.i.getConfig().getDouble("杀戮.冷却");
			showParticle = Main.i.getConfig().getBoolean("杀戮.粒子.显示");
			showSound = Main.i.getConfig().getBoolean("杀戮.声音.显示");
			ignoreArmor = Main.i.getConfig().getBoolean("杀戮.伤害.真伤");
			filterPlayers = Main.i.getConfig().getBoolean("杀戮.过滤玩家");
			attributePluginOnly = Main.i.getConfig().getBoolean("杀戮.伤害.只使用属性插件");
		}
		catch ( Exception e ) {
			interval = 20L;
			damageFormula = "2";
			duration = - 1D;
			delay = 0L;
			radius = 3.0D;
			height = 1.0D;
			amount = 1;
			fdUp = 0.0D;
			fdDown = 0.0D;
			showDamage = true;
			cooldown = 5D;
			showParticle = true;
			showSound = true;
			ignoreArmor = true;
			filterPlayers = false;
			attributePluginOnly = true;
			Logger.log(Main.i, "&c[ERROR] &f配置文件出现错误, 已使用默认参数: &e" + e.getMessage());
		}
	}
	
	public void unregister () {
		AKTaskUtil.unregister(player.getUniqueId());
		task = null;
		REG_TASK.remove(player.getUniqueId());
		if ( C_ToggleKiller.PLAYER_TOGGLE.containsKey(player.getUniqueId()) && C_ToggleKiller.PLAYER_TOGGLE.get(player.getUniqueId()) ) {
			Mesa.send(player, Y.getString(DF.lang.getPath(), "prefix") + Y.getString(DF.lang.getPath(), "messages.toggle") + " &7(&c关闭&7)");
			C_ToggleKiller.PLAYER_TOGGLE.remove(player.getUniqueId());
		}
	}
	
	private void damage (LivingEntity e) {
		if ( e == null || ! e.isValid() || e.isDead() || e.isInvulnerable() ) return;
		double damage = attributePluginOnly ? 0 : getDamage();
		if ( damage <= 0 && ! attributePluginOnly ) return;
		e.damage(damage, player);
		if ( e.getLastDamage() <= 0 && ! attributePluginOnly ) return;
		if ( showDamage ) sendDamageMessage(e, Formula.preciseDouble(e.getLastDamage(), 1));
		if ( showParticle ) Beam.send(e, player);
		if ( showSound ) player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_HURT, 0.5f, 1.2f);
	}
	
	public double getDamage () {
		try {
			if ( fdUp == 0 && fdDown == 0 ) return getOriginalDamage();
			double coefficient = Math.random() * (fdUp + fdDown) - fdDown;
			return Formula.preciseDouble(Formula.get(player, damageFormula) * (1 + coefficient), 1);
		}
		catch ( Exception e ) {
			Logger.log(Main.i, "&c[ERROR] &f计算伤害时发生错误, 已注销杀戮事件: &e" + e.getMessage());
			Mesa.send(player, Y.getString(DF.lang.getPath(), "prefix") + Y.getString(DF.lang.getPath(), "warn.formula_error"));
			unregister();
			return 0;
		}
	}
	
	private void sendDamageMessage (Entity e, double damage) {
		if ( ! showDamage ) return;
		Mesa.send(player, "&f对 &7" + (e.getCustomName() != null ? e.getCustomName() : e.getName()) + " &f造成 &e" + damage + " &f伤害");
	}
	
	public double getOriginalDamage () {
		return Formula.get(player, damageFormula);
	}
	
	public AKTask register () {
		AKTaskUtil.register(player.getUniqueId(), task);
		return this;
	}
	
	public AKTask run () {
		AKTaskUtil.run(player.getUniqueId());
		return this;
	}
	
	public AKTask runAsync () {
		AKTaskUtil.runAsync(player.getUniqueId());
		return this;
	}
	
	public AKTask runLater () {
		AKTaskUtil.runLater(player.getUniqueId(), delay);
		return this;
	}
	
	public AKTask runLaterAsync () {
		AKTaskUtil.runLaterAsync(player.getUniqueId(), delay);
		return this;
	}
	
	public AKTask runTimer () {
		AKTaskUtil.runTimer(player.getUniqueId(), delay, interval);
		return this;
	}
	
	public AKTask runTimerAsync () {
		AKTaskUtil.runTimerAsync(player.getUniqueId(), delay, interval);
		return this;
	}
	
	public AKTask stop () {
		Consumer<UUID> extraFunction = uuid -> {
			Player p = Bukkit.getPlayer(uuid);
			sendStopMessage(p);
			C_ToggleKiller.PLAYER_TOGGLE.remove(uuid);
		};
		AKTaskUtil.stop(player.getUniqueId(), extraFunction);
		return this;
	}
	
	private static void sendStopMessage (Player player) {
		Mesa.send(player, Y.getString(DF.lang.getPath(), "prefix") + Y.getString(DF.lang.getPath(), "warn.timeout"));
	}
	
	public AKTask stopLater () {
		if ( duration < 0 ) return this;
		Consumer<UUID> extraFunction = uuid -> {
			Player p = Bukkit.getPlayer(uuid);
			sendStopMessage(p);
			C_ToggleKiller.PLAYER_TOGGLE.remove(uuid);
		};
		AKTaskUtil.stopLater(player.getUniqueId(), duration, extraFunction);
		return this;
	}
	
	public boolean checkCooldown () {
		PD pd = PD.get(player);
		if ( System.currentTimeMillis() - pd.lastAKTime < cooldown * 1000 ) {
			Mesa.send(player, Y.getString(DF.lang.getPath(), "prefix") + getRestCooldown(Y.getString(DF.lang.getPath(), "warn.cooldown")));
			return false;
		}
		return true;
	}
	
	private String getRestCooldown (String str) {
		if ( str == null ) return null;
		return str.replace("{time}", Formula.preciseDouble((cooldown * 1000 - (System.currentTimeMillis() - PD.get(player).lastAKTime)) / 1000, 2).toString() + "秒");
	}
}
