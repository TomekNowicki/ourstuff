package pollub.labs.ourstuff.ui.views;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;
import pollub.labs.ourstuff.config.UiConfiguration;
import pollub.labs.ourstuff.domain.Rental;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.domain.UserRole;
import pollub.labs.ourstuff.security.AppSecurityService;
import pollub.labs.ourstuff.service.BroadcastService;
import pollub.labs.ourstuff.service.RentalService;
import pollub.labs.ourstuff.service.UserService;
import pollub.labs.ourstuff.ui.components.RentalGridFactory;
import pollub.labs.ourstuff.ui.layouts.MainLayout;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Route(value = "pulpit/user", layout = MainLayout.class)
@PageTitle("My Pulpit")
@RolesAllowed({UserRole.STANDARD_USER})
@RequiredArgsConstructor
public class UserPulpitView extends VerticalLayout 
                            implements AfterNavigationObserver {

    private final AppSecurityService securityService;
    private final RentalService rentalService;
    private final RentalGridFactory rentalGridFactory;
    private final BroadcastService broadcastService;
    private final UiConfiguration uiConfiguration;
    private final UserService userService;

    private User currentUser;
    private Paragraph rightsInfo = new Paragraph();

    private Grid<Rental> myBookingsGrid;
    private Grid<Rental> othersBookingGrid;
    private Grid<Rental> myBorrowsGrid;
    private Grid<Rental> myLendsGrid;

    private Registration broadcasterRegistration;


    @PostConstruct
    public void init() {

      currentUser = securityService.getCurrentUser().orElseThrow();

      setWidthFull();
      setMaxWidth(uiConfiguration.maxWidth());
      getStyle().setMargin(uiConfiguration.marginStyle());

      add(new H1(getTranslation("userPulpit.header")));
      add(rightsInfo);

      add(new Section(new H2(getTranslation("userPulpit.myBookings"))));

      myBookingsGrid = rentalGridFactory.create(
        RentalGridFactory.GridFunction.MY_BOOKINGS
      );
      add(myBookingsGrid);

      add(new Section(new H2(getTranslation("userPulpit.othersBookings"))));

      othersBookingGrid = rentalGridFactory.create(
        RentalGridFactory.GridFunction.OTHERS_BOOKINGS
      );
      add(othersBookingGrid);

      add(new Section(new H2(getTranslation("userPulpit.myBorrows"))));

      myBorrowsGrid = rentalGridFactory.create(
        RentalGridFactory.GridFunction.MY_BORROWS
      );
      add(myBorrowsGrid);

      add(new Section(new H2(getTranslation("userPulpit.myLends"))));

      myLendsGrid = rentalGridFactory.create(
        RentalGridFactory.GridFunction.MY_LENDS
      );
      add(myLendsGrid);
    }

    private void updateView() {  //Nie będą null

        rightsInfo.setText(
            userService.hasBookingRights(currentUser)
                ? getTranslation("userPulpit.bookingRightsYes")
                : getTranslation("userPulpit.bookingRightsNo")
        );

        myBookingsGrid.setItems(
            rentalService.getActiveBookingsMadeBy(currentUser)
        );
        
        othersBookingGrid.setItems(
            rentalService.getActiveBookingsMadeFor(currentUser)
        );
        
        myBorrowsGrid.setItems(
            rentalService.getActiveRentalsMadeBy(currentUser)
        );
        
        myLendsGrid.setItems(
            rentalService.getActiveLendingsMadeBy(currentUser)
        );
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {

        updateView();
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {

        UI ui = attachEvent.getUI();

        // Rejestrujemy ten konkretny interfejs użytkownika w globalnej liście
        broadcasterRegistration = broadcastService.register(event -> {
            ui.access(() -> updateView());
        });
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {

        if(broadcasterRegistration == null) return;
        // Bardzo ważne! Usuwamy słuchacza, gdy użytkownik zamknie kartę
        broadcasterRegistration.remove(); 
        broadcasterRegistration = null;
    }

}
