import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComponent;

// Holds the current UI language and notifies every registered view when it changes (Observer).
final class I18n
{
    enum Language
    {
        ZH(Locale.TRADITIONAL_CHINESE),
        EN(Locale.ENGLISH);

        final Locale locale;

        Language(Locale locale)
        {
            this.locale = locale;
        }
    }

    interface Listener
    {
        void languageChanged();
    }

    private static Language current = Language.ZH;
    private static final List<Listener> listeners = new ArrayList<>();

    private I18n() {}

    static Language current()
    {
        return current;
    }

    static void addListener(Listener listener)
    {
        listeners.add(listener);
    }

    static void setLanguage(Language language)
    {
        current = language;
        // Built-in Swing dialogs (OK buttons, file chooser) follow the default locale.
        Locale.setDefault(language.locale);
        JComponent.setDefaultLocale(language.locale);
        for (Listener listener : listeners)
        {
            listener.languageChanged();
        }
    }

    static void toggle()
    {
        setLanguage(current == Language.ZH ? Language.EN : Language.ZH);
    }
}
