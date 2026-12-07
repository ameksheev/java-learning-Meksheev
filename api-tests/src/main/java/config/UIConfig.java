package config;

import org.aeonbits.owner.Config;

@Config.Sources("classpath:config.properties")
public interface UIConfig extends Config {

    @Config.Key("UI_URL")
    String url();

    @Config.Key("TIMEOUT")
    int timeout();

    @Config.Key("LOGGING")
    String logging();

    @Config.Key("ADMIN_LOGIN")
    String login();

    @Config.Key("ADMIN_PASSWORD")
    String password();

    @Config.Key("GOOD_NAME")
    String goodName();

    @Config.Key("GOOD_PRICE")
    double goodPrice();
}