package kwee.osmmapper.gui;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingUtilities;

import kwee.logger.MyLogger;
import kwee.mailSender.gui.EmailSenderGUI;
import kwee.osmmapper.lib.FotoIntegration;
import kwee.osmmapper.lib.MemoContent;

public class MailHandlingGui {
  private static final Logger LOGGER = MyLogger.getLogger();

  public static void startMailSender(OsmMapViewer osmViewer, String a_title) {
    ArrayList<MemoContent> memocontarr = osmViewer.getMemoContArr();
    FotoIntegration fotoIntegration = osmViewer.getFotoIntegration();

    SwingUtilities.invokeLater(() -> {

      // 1. Prepare receivers
      List<EmailSenderGUI.RecipientData> recipients = new ArrayList<>();
      memocontarr.forEach(memo -> {
        String pictureIdx = memo.getPostcode().replace(" ", "").toUpperCase()
            + memo.getHousenumber().replace(" ", "").toUpperCase();
        List<File> attFiles = fotoIntegration.getFotosVoorAdres(pictureIdx);

        String l_address = memo.getStreet() + " " + memo.getHousenumber();
        EmailSenderGUI.RecipientData recepdata = new EmailSenderGUI.RecipientData(memo.getMailaddress(),
            memo.getSurname(), memo.getFamilyname(), attFiles, l_address, memo.getPostcode(), memo.getCity());

        recipients.add(recepdata);
        if (attFiles.size() > 0) {
          LOGGER.log(Level.INFO,
              "Voor " + memo.getSurname() + " " + memo.getFamilyname() + " attachments: " + attFiles.size());
        }
      });

      // 2. SMTP configuration
      EmailSenderGUI.SMTPConfig smtpConfig = new EmailSenderGUI.SMTPConfig("smtp-mail.outlook.com", 587,
          "hoevelaken.duurzaam@outlook.com", "jouw-wachtwoord", "cc", "hoevelaken.duurzaam@proton.me",
          "Hoevelaken Duurzaam");

      // 3. Message configuration
      String berichtTemplate = "";

      berichtTemplate = "Beste {voornaam} {achternaam},\n\n" + "Hierbij ontvangt u uw warmtescan foto.\n\n"
          + " Adres : \n" + "{straat_nr} \n{postcode} {plaats}\n\n" + "Met vriendelijke groet,\n"
          + "Het Buurkracht team Hoevelaken Duurzaam";

      EmailSenderGUI.MessageConfig messageConfig = new EmailSenderGUI.MessageConfig(
          "Uw persoonlijke documenten - {datum}", berichtTemplate);

      // 4. Attachments for all receivers
      List<File> commonAttachments = Arrays.asList(new File("C:/documenten/algemeen/voorwaarden.pdf"),
          new File("C:/documenten/algemeen/privacybeleid.docx"));

      // 5. Start Mail GUI
      EmailSenderGUI gui = new EmailSenderGUI(a_title, recipients, smtpConfig, messageConfig, commonAttachments);

      gui.setVisible(true);
      gui.setLocationRelativeTo(null); // Centreer op scherm

      // Optional: Show number items loaded
      LOGGER.log(Level.INFO, "GUI gestart met " + recipients.size() + " ontvangers");
    });
  }
}
