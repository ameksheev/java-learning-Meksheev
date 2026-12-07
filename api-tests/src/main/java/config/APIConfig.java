package config;

import org.aeonbits.owner.Config;

@Config.Sources("classpath:config.properties")
public interface APIConfig extends Config {

    @Config.Key("API_URL")
    String url();
}