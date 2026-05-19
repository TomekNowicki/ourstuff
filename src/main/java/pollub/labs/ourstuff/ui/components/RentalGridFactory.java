package pollub.labs.ourstuff.ui.components;

import java.time.Duration;
import java.util.Locale;
import org.springframework.stereotype.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import pollub.labs.ourstuff.domain.Rental;
import pollub.labs.ourstuff.service.BroadcastService;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.RentalService;
import pollub.labs.ourstuff.service.TranslationProvider;
import pollub.labs.ourstuff.service.UserService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RentalGridFactory {

  public enum GridFunction {
      MY_BOOKINGS,
      OTHERS_BOOKINGS,
      MY_BORROWS,
      MY_LENDS
  };

  private final BroadcastService broadcastService;
  private final AvatarFactory avatarFactory;
  private final ElementService elementService;
  private final RentalService rentalService;
  private final UserService userService;
  private final TranslationProvider translator;

  public Grid<Rental> create(GridFunction gridFunction) {

    Locale uiLocale = UI.getCurrent().getLocale();

    var grid = new Grid<Rental>();

    grid.setSelectionMode(Grid.SelectionMode.NONE);
    grid.setAllRowsVisible(true);

    grid
     .addComponentColumn(
        rental -> avatarFactory.create(rental.getItem(),true)
     )
     .setHeader(translator.getTranslation("rentalGrid.what", uiLocale));


    switch (gridFunction) {

      case MY_BOOKINGS, MY_BORROWS -> grid
       .addComponentColumn(
         rental ->avatarFactory.create(rental.getItem().getOwner(), true)
       )
       .setHeader(translator.getTranslation("rentalGrid.from", uiLocale));

      case OTHERS_BOOKINGS, MY_LENDS -> grid
       .addComponentColumn(
           rental -> avatarFactory.create(rental.getRenter(), true)
       )
       .setHeader(translator.getTranslation("rentalGrid.who", uiLocale));
    }


    switch (gridFunction) {

       case MY_BOOKINGS, OTHERS_BOOKINGS -> grid
        .addColumn(
          booking -> elementService.instantToLocalDate(booking.getBooking())
        )
        .setHeader(translator.getTranslation("rentalGrid.when", uiLocale));

       case MY_BORROWS, MY_LENDS -> grid
        .addColumn(
          rental -> {
           var deadline = rental.getPickUp()
                            .plus(Duration.ofDays(rental.getItem()
                            .getMaxDays()));
           return elementService.formatInstant(deadline, "yyyy-MM-dd HH:mm");
          }
       )
       .setHeader(translator.getTranslation("rentalGrid.when", uiLocale));
    }


    if(
        gridFunction == GridFunction.MY_BOOKINGS ||
        gridFunction == GridFunction.OTHERS_BOOKINGS
    ){

      grid
       .addComponentColumn(booking -> {

         var cancelIcon = VaadinIcon.CLOSE.create();

         cancelIcon.addClickListener(click1 -> {

          var dialog = new ConfirmDialog();

          dialog.setHeader(translator.getTranslation(
            "rentalGrid.cancelDialog.header", uiLocale
          ));

          dialog.setText(translator.getTranslation(
            "rentalGrid.cancelDialog.question",
            uiLocale,
            booking.getItem().getLabel()
          ));

          dialog.setCancelable(true);
 
          dialog.setConfirmText(translator.getTranslation(
            "rentalGrid.dialog.yes", uiLocale
          ));

          dialog.addConfirmListener( click2 -> {
              try{
                  rentalService.cancelBooking(booking);
                  broadcastService.broadcast(broadcastService.createEvent());
              }catch(Exception ignore){}
            }
          );

          dialog.open();
        });

        return cancelIcon;
       }
      )
      .setHeader(translator.getTranslation("rentalGrid.cancel", uiLocale));
    }

    if(gridFunction == GridFunction.MY_BOOKINGS) {

      grid
       .addComponentColumn(booking -> {

          if(!userService.hasBookingRights(booking.getRenter())) {
            return VaadinIcon.LOCK.create();
          }

          var pickUpIcon = VaadinIcon.HANDSHAKE.create();

          pickUpIcon.addClickListener(click1 -> {
            
            var dialog = new ConfirmDialog();
            
            dialog.setHeader(translator.getTranslation(
              "rentalGrid.pickUpDialog.header", uiLocale
            ));
            
            dialog.setText(translator.getTranslation(
              "rentalGrid.pickUpDialog.question",
               uiLocale,
               booking.getItem().getLabel()
            ));

            dialog.setCancelable(true);

            dialog.setConfirmText(translator.getTranslation(
              "rentalGrid.dialog.yes", uiLocale
            ));

            dialog.addConfirmListener(event -> {
                try{
                     rentalService.pickUpItem(booking);
                     broadcastService.broadcast(
                        broadcastService.createEvent()
                     );
                }catch(Exception ignored){}
            });
 
            dialog.open();
          });

         return pickUpIcon;
        }
       )
       .setHeader(translator.getTranslation("rentalGrid.pickUp", uiLocale));
    }


    if(gridFunction == GridFunction.MY_LENDS) {

      grid.addComponentColumn(lending -> {

        var droppOffIcon = VaadinIcon.HANDSHAKE.create();

        droppOffIcon.addClickListener(click1 -> {

          var dialog = new ConfirmDialog();

          dialog.setHeader(translator.getTranslation(
            "rentalGrid.dropOffDialog.header", uiLocale
          ));

          dialog.setText(translator.getTranslation(
            "rentalGrid.dropOffDialog.question",
            uiLocale,
            lending.getItem().getLabel()
          ));
 
          dialog.setCancelable(true);

          dialog.setConfirmText("Yes");

          dialog.addConfirmListener(click2 -> {
              try {
                    rentalService.dropOffItem(lending);
                    broadcastService.broadcast(
                        broadcastService.createEvent()
                    );
              } catch (Exception ignored) {}
          });

          dialog.open();

         }
        );

        return droppOffIcon;

       }
      )
      .setHeader(translator.getTranslation("rentalGrid.dropOff", uiLocale));
    }

    return grid;

  }
}