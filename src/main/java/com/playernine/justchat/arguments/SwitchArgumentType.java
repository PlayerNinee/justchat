package com.playernine.justchat.arguments;

import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

public class SwitchArgumentType implements ArgumentType<Boolean> {
    private static final DynamicCommandExceptionType INVALID_SWITCH = new DynamicCommandExceptionType(
            value -> new LiteralMessage("Invalid switch, expected on/off but found '" + value + "'"));
    private static final SimpleCommandExceptionType EXPECTED_SWITCH = new SimpleCommandExceptionType(
            new LiteralMessage("Expected on/off"));

    private SwitchArgumentType() {
    }

    public static SwitchArgumentType sswitch() {
        return new SwitchArgumentType();
    }

    public static boolean getSwitch(final CommandContext<?> context, final String name) {
        return context.getArgument(name, Boolean.class);
    }

    @Override
    public Boolean parse(StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        var value = reader.readString();

        if (value.isEmpty()) {
            throw EXPECTED_SWITCH.create();
        }

        if (value.equals("on")) {
            return true;
        } else if (value.equals("off")) {
            return false;
        } else {
            reader.setCursor(start);
            throw INVALID_SWITCH.createWithContext(reader, value);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context,
            final SuggestionsBuilder builder) {
        if ("on".startsWith(builder.getRemainingLowerCase())) {
            builder.suggest("on");
        }
        if ("off".startsWith(builder.getRemainingLowerCase())) {
            builder.suggest("off");
        }
        return builder.buildFuture();
    }
}
