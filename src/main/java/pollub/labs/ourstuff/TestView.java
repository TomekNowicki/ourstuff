package pollub.labs.ourstuff;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Hello, World!")
public class TestView extends VerticalLayout {

    public TestView() {
        add(new H1("Hello, World!"));
    }
}