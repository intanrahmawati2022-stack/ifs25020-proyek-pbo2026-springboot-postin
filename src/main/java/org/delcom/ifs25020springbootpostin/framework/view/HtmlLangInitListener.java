package org.delcom.ifs25020springbootpostin.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Mengisi atribut lang pada tag html (aksesibilitas, Axe: html-has-lang) dan mempercepat indikator loading. */
@Component
public class HtmlLangInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            var config = uiEvent.getUI().getLoadingIndicatorConfiguration();
            config.setFirstDelay(50);
            config.setSecondDelay(1000);
            config.setThirdDelay(3000);
            uiEvent.getUI().getPage().executeJs("document.documentElement.lang = 'id'");
        });
    }
}
