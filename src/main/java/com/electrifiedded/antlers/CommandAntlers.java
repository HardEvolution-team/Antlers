package com.electrifiedded.antlers;

import com.electrifiedded.archaiclib.modern.data.ModernVars;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.Random;

/** test aid: /antlers cabin [x z] | days <n> | state */
public class CommandAntlers extends CommandBase {
    @Override public String getName() { return "antlers"; }
    @Override public String getUsage(ICommandSender s) { return "/antlers cabin [x z] | days <n> | state"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public void execute(MinecraftServer server, ICommandSender s, String[] a) throws CommandException {
        if (a.length == 0) throw new WrongUsageException(getUsage(s));
        World w = s.getEntityWorld();
        ModernVars v = ModernVars.get(w, AntlersEvents.VARS);
        switch (a[0]) {
            case "cabin": {
                BlockPos p = s.getPosition();
                int x = a.length >= 3 ? parseInt(a[1]) : p.getX(), z = a.length >= 3 ? parseInt(a[2]) : p.getZ();
                boolean ok = AntlersMod.CABIN.build(w, x >> 4, z >> 4, new Random());
                s.sendMessage(new TextComponentString("cabin at chunk " + (x >> 4) + " " + (z >> 4) + ": " + ok));
                break;
            }
            case "days":
                v.setDouble("days", parseInt(a[1]));
                v.setBool("wendigospawn", parseInt(a[1]) >= 2);
                // fall through
            case "state":
                s.sendMessage(new TextComponentString("days=" + (int) v.getDouble("days") + " tick=" + (int) v.getDouble("day_number")
                        + " wendigospawn=" + v.getBool("wendigospawn") + " allowed=" + AntlersEvents.wendigoAllowed(w)));
                break;
            default: throw new WrongUsageException(getUsage(s));
        }
    }
}
