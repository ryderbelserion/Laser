package com.ryderbelserion.laser.commands.types;

import com.ryderbelserion.laser.core.api.annotations.ArgName;
import com.ryderbelserion.laser.core.api.annotations.other.Permission;
import com.ryderbelserion.laser.core.api.annotations.other.Suggestion;
import com.ryderbelserion.laser.core.api.annotations.types.Leaf;
import org.bukkit.command.CommandSender;

public class ReloadCommand {

    @Leaf(value = "reload", desc = "Reloads the plugin!")
    @Permission(permission = "fusion.reload", description = "Reloads the plugin!")
    public void execute(CommandSender sender, @Suggestion(type = int.class, name = "amount") @ArgName("amount") int amount) {
        sender.sendRichMessage("<yellow>%s Amount</yellow>".formatted(amount));
    }
}