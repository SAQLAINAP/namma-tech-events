package io.github.saqlainap.nammatechevents;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Lets the web app redraw the home-screen widget right after it writes new data. */
@CapacitorPlugin(name = "EventsWidget")
public class WidgetPlugin extends Plugin {
    @PluginMethod
    public void refresh(PluginCall call) {
        EventsWidget.refresh(getContext());
        call.resolve();
    }
}
