package pollub.labs.ourstuff.ui.components;

import org.springframework.stereotype.Component;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.textfield.TextArea;
import pollub.labs.ourstuff.domain.User;
import pollub.labs.ourstuff.service.ElementService;
import pollub.labs.ourstuff.service.ImageService;
import lombok.RequiredArgsConstructor;
import pollub.labs.ourstuff.domain.Item;

@Component
@RequiredArgsConstructor
public class AvatarFactory {

    private final ElementService elementService;
    private final ImageService imageService;

    public Avatar create(User user, boolean withPopover) {

        var userAvatar = new Avatar(
            user.getName(),
            imageService.toImageSrc(user.getPhoto())
        );

        if(!withPopover) return userAvatar;

        var popover = new Popover();
        popover.setTarget(userAvatar);

        var phoneLayout = new HorizontalLayout(
            
            VaadinIcon.PHONE.create(),
            
            new Paragraph(elementService.formatPhoneNumberWithCountry(
                user.getPhone())
            )
        );

        phoneLayout.setAlignItems(Alignment.CENTER);
        phoneLayout.setSpacing(true);

        var emailLayout = new HorizontalLayout(
            VaadinIcon.ENVELOPE.create(),
            new Paragraph(user.getEmail())  
        );

        emailLayout.setAlignItems(Alignment.CENTER);
        emailLayout.setSpacing(true);

        var info = new TextArea();
        info.setValue(user.getInfo());
        info.setReadOnly(true);
                
        popover.add(
            new Image(imageService.toImageSrc(user.getPhoto()),""),
            
            new Paragraph(user.getName()),
            
            new HorizontalLayout(
                new VerticalLayout(phoneLayout,emailLayout),
                new VerticalLayout(info)
            )
        );

        return userAvatar;
    }

    public Avatar create(Item item, boolean withPopover) {
        
        var itemAvatar = new Avatar(
            item.getLabel(),
            imageService.toImageSrc(item.getPhoto())
        );

        if(!withPopover) return itemAvatar;

        var popover = new Popover();
        popover.setTarget(itemAvatar);

        popover.add(
            new Image(imageService.toImageSrc(item.getPhoto()),""),
            new Paragraph(item.getLabel())
        );

        return itemAvatar;
    }
}
