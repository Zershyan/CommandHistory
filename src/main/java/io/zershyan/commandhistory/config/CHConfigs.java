package io.zershyan.commandhistory.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class CHConfigs {
    public static class Client {
        public static final ForgeConfigSpec SPEC;
        public static final ForgeConfigSpec.IntValue historyLimit;
        public static final ForgeConfigSpec.BooleanValue onlyCommand;
        public static final ForgeConfigSpec.BooleanValue separateHistories;
        public static final ForgeConfigSpec.ConfigValue<String> excludedCommands;

        static {
            ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
            builder.push("General");
            historyLimit = builder.comment("Maximum saved entries. Zero clears saved history.")
                    .defineInRange("historyLimit", 50, 0, 500);
            onlyCommand = builder.comment("Only save commands.").define("onlyCommand", true);
            separateHistories = builder.comment("Separate history by account and world/server on next login.")
                    .define("separateHistories", false);
            excludedCommands = builder.comment("Comma-separated command names without slashes.")
                    .define("excludedCommands", "login,l,register,reg,changepassword,changepass,unregister,auth,otp,2fa");
            builder.pop();
            SPEC = builder.build();
        }
    }
}
