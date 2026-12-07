package config;

import org.aeonbits.owner.ConfigFactory;

public class PROPS {

    public static final UIConfig uiConfig = ConfigFactory.create(UIConfig.class);
    public static final APIConfig apiConfig = ConfigFactory.create(APIConfig.class);

    static {
        System.out.println(uiConfig.url());
        System.out.println(apiConfig.url());
        System.out.println(uiConfig.timeout());
        System.out.println(uiConfig.logging());
        System.out.println(uiConfig.goodName());
        System.out.println(uiConfig.goodPrice());
    }
}