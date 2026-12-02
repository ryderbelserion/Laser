package com.ryderbelserion.laser.core.objects.types;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.ryderbelserion.laser.core.CommandRegistry;
import com.ryderbelserion.laser.core.ContextRegistry;
import com.ryderbelserion.laser.core.api.AbstractCommand;
import com.ryderbelserion.laser.core.api.AbstractProcessor;
import com.ryderbelserion.laser.core.api.annotations.Tree;
import com.ryderbelserion.laser.core.api.annotations.other.Permission;
import com.ryderbelserion.laser.core.api.annotations.types.Branch;
import com.ryderbelserion.laser.core.api.extensions.SenderExtension;
import com.ryderbelserion.laser.core.objects.meta.interfaces.CommandMeta;
import com.ryderbelserion.laser.core.objects.meta.MetaKey;
import com.ryderbelserion.laser.core.objects.meta.types.PermissionMeta;
import net.kyori.adventure.audience.Audience;
import com.ryderbelserion.laser.core.api.AbstractLogger;
import org.jspecify.annotations.NonNull;
import java.lang.reflect.Method;
import java.util.Optional;

public class TreeCommandProcessor<CS, S extends Audience> extends AbstractProcessor<CS, S> {

    private final AbstractCommand command;

    /**
     * Builds the initial start of the literal chain, which is usually /laser
     *
     * @param command the parent class
     */
    public TreeCommandProcessor(
            @NonNull final CommandRegistry<CS, S> commandRegistry,
                                @NonNull final ContextRegistry<CS> contextRegistry,
                                @NonNull final SenderExtension<CS, S> extension,
                                @NonNull final AbstractCommand command,
                                @NonNull final AbstractLogger logger
    ) {
        super(commandRegistry, contextRegistry, extension, command, logger, new CommandMeta.@NonNull Builder());

        this.command = command;

        final Class<?> klass = this.command.getClass();

        final Tree tree = klass.getAnnotation(Tree.class);
        final String value = tree.value();

        this.literal = LiteralArgumentBuilder.literal(value);

        this.builder.add(MetaKey.description, tree.desc());
        this.builder.add(MetaKey.aliases, tree.aliases());
        this.builder.add(MetaKey.literal, value);
        this.builder.add(MetaKey.klass, klass);

        Optional.ofNullable(klass.getAnnotation(Permission.class)).ifPresent(permission -> this.builder.add(MetaKey.permission, new PermissionMeta<>(extension, permission).init()));
    }

    @Override
    public @NonNull final LiteralArgumentBuilder<CS> literal() {
        return this.literal;
    }

    @Override
    public @NonNull final TreeCommandProcessor<CS, S> build() {
        this.builder.get(MetaKey.klass).ifPresent(klass -> {
            final Method[] methods = klass.getDeclaredMethods();

            flower(methods).ifPresent(flower -> flower.build(this.literal));

            leaf(methods).forEach(leaf -> leaf.build(this.literal));
        });

        for (final Object branch : this.command.getBranches()) {
            final Class<?> klass = branch.getClass();

            if (!klass.isAnnotationPresent(Branch.class)) {
                leaf(branch, klass.getDeclaredMethods()).forEach(leaf -> leaf.build(this.literal)); // process leaf commands if it's not a branch class.

                continue;
            }

            final BranchCommandProcessor<CS, S> processor = new BranchCommandProcessor<>(
                    this.commandRegistry,
                    this.contextRegistry,
                    this.extension,
                    this.logger,
                    branch
            );

            this.literal.then(processor.build().literal());
        }

        return this;
    }

    @Override
    public @NonNull final CommandMeta meta() {
        return this.builder;
    }
}