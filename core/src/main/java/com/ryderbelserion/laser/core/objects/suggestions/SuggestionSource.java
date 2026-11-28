package com.ryderbelserion.laser.core.objects.suggestions;

import com.mojang.brigadier.context.CommandContext;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record SuggestionSource<S> (String input, CommandContext<S> context, S sender) {}