package gg.gianluca.luckyblocks.actions;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ActionUtil {
    
    private static ActionUtil instance;
    private final Plugin plugin;
    private final Map<String, ActionData> actions = new ConcurrentHashMap<>();
    private final Map<Class<?>, Translator<?>> translators = new ConcurrentHashMap<>();
    
    private ActionUtil(Plugin plugin) {
        this.plugin = plugin;
        registerDefaultTranslators();
    }
    
    public static ActionUtil init(Plugin plugin) {
        if (instance == null) {
            instance = new ActionUtil(plugin);
        }
        return instance;
    }
    
    public static ActionUtil getInstance() {
        return instance;
    }
    
    public Plugin getPlugin() {
        return plugin;
    }
    
    private void registerDefaultTranslators() {
        registerTranslator(String.class, new StringTranslator());
        registerTranslator(Integer.class, new IntegerTranslator());
        registerTranslator(int.class, new IntegerTranslator());
        registerTranslator(Double.class, new DoubleTranslator());
        registerTranslator(double.class, new DoubleTranslator());
        registerTranslator(Boolean.class, new BooleanTranslator());
        registerTranslator(boolean.class, new BooleanTranslator());
    }
    
    public <T> void registerTranslator(Class<T> clazz, Translator<T> translator) {
        translators.put(clazz, translator);
    }
    
    public void registerActionClass(Class<? extends Action> actionClass, String actionName, Class<?>... argTypes) {
        try {
            Method method = actionClass.getDeclaredMethod("execute", 
                prependPlayerClass(argTypes));
            actions.put(actionName.toUpperCase(), new ActionData(actionClass, method, argTypes));
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("Action class must have an execute method with Player as first parameter", e);
        }
    }
    
    private Class<?>[] prependPlayerClass(Class<?>... argTypes) {
        Class<?>[] allTypes = new Class<?>[argTypes.length + 1];
        allTypes[0] = Player.class;
        System.arraycopy(argTypes, 0, allTypes, 1, argTypes.length);
        return allTypes;
    }
    
    public void executeActions(Player player, String... actions) {
        executeActions(player, Arrays.asList(actions));
    }
    
    public void executeActions(Player player, List<String> actions) {
        for (String action : actions) {
            if (action == null || action.trim().isEmpty() || action.trim().startsWith("#")) {
                continue; // Skip empty lines and comments
            }
            executeAction(player, action);
        }
    }
    
    private void executeAction(Player player, String actionString) {
        if (actionString == null || actionString.trim().isEmpty()) {
            return;
        }
        
        actionString = actionString.trim();
        
        if (!actionString.startsWith("[") || !actionString.contains("]")) {
            return;
        }
        
        int closeBracket = actionString.indexOf("]");
        String actionType = actionString.substring(1, closeBracket).toUpperCase();
        String actionData = actionString.substring(closeBracket + 1).trim();
        
        // Parse modifiers: {chance:X} or {delay:X}
        int chance = 100;
        int delay = 0;
        
        if (actionData.startsWith("{")) {
            int modifierEnd = actionData.indexOf("}");
            if (modifierEnd != -1) {
                String modifier = actionData.substring(1, modifierEnd);
                actionData = actionData.substring(modifierEnd + 1).trim();
                
                if (modifier.startsWith("chance:")) {
                    try {
                        chance = Integer.parseInt(modifier.substring(7));
                    } catch (NumberFormatException ignored) {}
                } else if (modifier.startsWith("delay:")) {
                    try {
                        delay = Integer.parseInt(modifier.substring(6));
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        
        // Check chance
        if (chance < 100) {
            if (new java.util.Random().nextInt(100) >= chance) {
                return; // Failed chance check
            }
        }
        
        // Execute with or without delay
        final String finalActionType = actionType;
        final String finalActionData = actionData;
        
        if (delay > 0) {
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                executeActionNow(player, finalActionType, finalActionData);
            }, delay);
        } else {
            executeActionNow(player, finalActionType, finalActionData);
        }
    }
    
    private void executeActionNow(Player player, String actionType, String actionData) {
        ActionData data = actions.get(actionType);
        if (data == null) {
            return;
        }
        
        try {
            // Use ~~ as separator to avoid conflicts with MiniMessage syntax
            String[] args;
            if (actionData.contains("~~")) {
                args = actionData.split("~~", -1); // -1 to keep empty strings
            } else {
                // If no separator, treat entire data as single argument
                args = new String[]{actionData};
            }
            
            Object[] translatedArgs = new Object[data.argTypes.length + 1];
            translatedArgs[0] = player;
            
            for (int i = 0; i < data.argTypes.length; i++) {
                if (i >= args.length || args[i] == null) {
                    translatedArgs[i + 1] = getDefaultValue(data.argTypes[i]);
                } else {
                    String argValue = args[i].trim();
                    Translator<?> translator = translators.get(data.argTypes[i]);
                    if (translator == null) {
                        translatedArgs[i + 1] = argValue;
                    } else {
                        translatedArgs[i + 1] = translator.translate(player, argValue);
                    }
                }
            }
            
            data.method.invoke(null, translatedArgs);
        } catch (IllegalAccessException | InvocationTargetException | TranslationException e) {
            // Silently fail - actions may have invalid parameters
        }
    }
    
    private Object getDefaultValue(Class<?> type) {
        if (type == int.class || type == Integer.class) return 0;
        if (type == double.class || type == Double.class) return 0.0;
        if (type == boolean.class || type == Boolean.class) return false;
        return null;
    }
    
    private static class ActionData {
        final Class<? extends Action> actionClass;
        final Method method;
        final Class<?>[] argTypes;
        
        ActionData(Class<? extends Action> actionClass, Method method, Class<?>[] argTypes) {
            this.actionClass = actionClass;
            this.method = method;
            this.argTypes = argTypes;
        }
    }
    
    public interface Translator<T> {
        T translate(Player player, String input) throws TranslationException;
    }
    
    public static class TranslationException extends Exception {
        public TranslationException(String message) {
            super(message);
        }
    }
    
    private static class StringTranslator implements Translator<String> {
        @Override
        public String translate(Player player, String input) {
            return input;
        }
    }
    
    private static class IntegerTranslator implements Translator<Integer> {
        @Override
        public Integer translate(Player player, String input) throws TranslationException {
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                throw new TranslationException("Invalid integer: " + input);
            }
        }
    }
    
    private static class DoubleTranslator implements Translator<Double> {
        @Override
        public Double translate(Player player, String input) throws TranslationException {
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                throw new TranslationException("Invalid double: " + input);
            }
        }
    }
    
    private static class BooleanTranslator implements Translator<Boolean> {
        @Override
        public Boolean translate(Player player, String input) throws TranslationException {
            if (input.equalsIgnoreCase("true")) return true;
            if (input.equalsIgnoreCase("false")) return false;
            throw new TranslationException("Invalid boolean: " + input);
        }
    }
}
