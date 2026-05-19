package pollub.labs.ourstuff.ui.components;

import pollub.labs.ourstuff.service.UserService;
import java.util.Locale;
import org.springframework.stereotype.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.card.CardVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import pollub.labs.ourstuff.domain.Item;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.service.BroadcastService;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.ImageService;
import pollub.labs.ourstuff.service.ItemService;
import pollub.labs.ourstuff.service.RentalService;
import pollub.labs.ourstuff.service.TranslationProvider;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ItemCardFactory {

    private final UserService userService;
    private final ImageService imageService;
    private final AvatarFactory avatarFactory;
    private final ElementService elementService;
    private final RentalService rentalService;
    private final ItemService itemService;
    private final BroadcastService broadcastService;
    private final NotificationFactory notificationFactory;
    private final TranslationProvider translator;

    public Card create(Item item, User forUser) {

        Locale uiLocale = UI.getCurrent().getLocale();

        var card = new Card();
        card.addThemeVariants(
            CardVariant.LUMO_OUTLINED,
            CardVariant.LUMO_ELEVATED
        );

        card.setMedia(new Image(
            imageService.toImageSrc(item.getPhoto()),
            item.getLabel()
            )
        );
        
        card.setHeaderPrefix(avatarFactory.create(
            item.getOwner(),
            true
            )
        );

        card.setTitle(new Div(item.getLabel()));

        card.setSubtitle(new Div(
            translator.getTranslation(
                "item.label.since", uiLocale) + " " +
                elementService.instantToLocalDate(item.getSince())
        ));

        card.add(new Div(item.getDetails()));

        var layout = new HorizontalLayout();
        layout.setJustifyContentMode(
            FlexComponent.JustifyContentMode.END);

        Button bookButton = new Button(
            translator.getTranslation("button.book", uiLocale));

        switch(item.getStatus()){

            case AVAILABLE:

                layout.add(new Div(
                    translator.getTranslation(
                        "itemCard.available",
                        uiLocale,
                        item.getMaxDays()
                        )
                ));

                if(!userService.hasBookingRights(forUser)) break;
                layout.add(bookButton);
                break;
            
            case SUSPENDED:

                layout.add(
                    translator.getTranslation(
                        "itemCard.suspended",
                        uiLocale)
                );
                break;
            
            case BOOKED:

                var booker 
                    = rentalService.getUserWhoBookedBy(item);

                layout.add(translator.getTranslation(
                    "itemCard.booked",
                    uiLocale
                    )
                );
                
                layout.add(avatarFactory.create(booker, true)); 
                break;

            case RENTED:

                var borrower
                    = rentalService.getUserWhoBorrowedBy(item);

                layout.add(new Div(
                    translator.getTranslation(
                        "itemCard.borrowed",
                        uiLocale
                    )
                ));
                
                layout.add(avatarFactory.create(borrower, true));    
                break;

            case RETIRED:
                layout.add(new Div(translator.getTranslation(
                    "itemCard.retired",
                    uiLocale
                    )
                ));
                break;
        }
        
        card.add(layout);

        if(bookButton.getParent().isPresent()) {
        
          bookButton.addClickListener(click -> {

              try{

                  var rental = itemService.bookItem(item, forUser);
                  if(rental == null) throw new RuntimeException();

                  bookButton.setText(translator.getTranslation(
                    "itemCard.done", uiLocale
                  ));
                  
                  broadcastService.broadcast(
                    broadcastService.createEvent()
                  );
                
              } catch(Exception ignore) {
                  notificationFactory
                      .create(translator.getTranslation(
                           "notification.refreshPage", uiLocale)
                      )
                      .open();
              } finally {
                  bookButton.setEnabled(false);
              }
          });
        }

        return card;
    }
}