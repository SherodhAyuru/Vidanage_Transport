package lk.ijse.vidanage_transport;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

class ProjectIntegrityTest {

    private static final List<String> REPORTS = List.of(
            "hire_invoice",
            "payment_receipt",
            "booking_report",
            "income_report",
            "vehicle_utilization_report",
            "payment_report",
            "maintenance_report"
    );

    private static final List<String> VIEWS = List.of(
            "Login",
            "ForgotPassword",
            "Dashboard",
            "Vehicle",
            "Driver",
            "Customer",
            "Booking",
            "Hire",
            "Payment",
            "Maintenance",
            "Report",
            "UserManagement",
            "Settings",
            "BackupRestore"
    );

    @Test
    void allJasperReportTemplatesCompileCleanly() throws Exception {
        for (String name : REPORTS) {
            String path = "/reports/" + name + ".jrxml";
            try (InputStream in = VidanageTransportApp.class.getResourceAsStream(path)) {
                assertNotNull(in, "Missing report resource: " + path);
                JasperReport compiled = JasperCompileManager.compileReport(in);
                assertNotNull(compiled, "Failed compiling report: " + name);
            }
        }
    }

    @Test
    void allFxmlControllersIdsHandlersAndImagesResolve() throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);

        for (String view : VIEWS) {
            String path = "/views/" + view + ".fxml";
            try (InputStream in = VidanageTransportApp.class.getResourceAsStream(path)) {
                assertNotNull(in, "Missing FXML resource: " + path);
                Document doc = dbf.newDocumentBuilder().parse(in);
                Element root = doc.getDocumentElement();
                String controllerName = root.getAttributeNS("http://javafx.com/javafx/1", "controller");
                if (controllerName == null || controllerName.isEmpty()) {
                    controllerName = root.getAttribute("fx:controller");
                }
                assertNotNull(controllerName, "Missing fx:controller in " + path);
                assertTrue(!controllerName.isEmpty(), "Empty fx:controller in " + path);

                Class<?> controllerClass = Class.forName(controllerName);
                verifyNodeTree(root, controllerClass, view);
            }
        }
    }

    private void verifyNodeTree(Node node, Class<?> controllerClass, String view) {
        if (node instanceof Element el) {
            NamedNodeMap attrs = el.getAttributes();
            for (int i = 0; i < attrs.getLength(); i++) {
                Node attr = attrs.item(i);
                String name = attr.getNodeName();
                String val = attr.getNodeValue();

                if ("fx:id".equals(name)) {
                    assertTrue(hasField(controllerClass, val),
                            view + ".fxml fx:id='" + val + "' missing @FXML field on " + controllerClass.getSimpleName());
                } else if (("onAction".equals(name) || "onMouseClicked".equals(name)) && val.startsWith("#")) {
                    String methodName = val.substring(1);
                    assertTrue(hasMethod(controllerClass, methodName),
                            view + ".fxml handler '#" + methodName + "' missing on " + controllerClass.getSimpleName());
                } else if ("url".equals(name) && val.startsWith("@../images/")) {
                    String imgName = val.substring("@../images/".length()).replace("%20", " ");
                    URL url = VidanageTransportApp.class.getResource("/images/" + imgName);
                    assertNotNull(url, view + ".fxml references missing image: /images/" + imgName);
                }
            }
        }
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            verifyNodeTree(children.item(i), controllerClass, view);
        }
    }

    private boolean hasField(Class<?> cls, String name) {
        return Arrays.stream(cls.getDeclaredFields()).map(Field::getName).anyMatch(name::equals);
    }

    private boolean hasMethod(Class<?> cls, String name) {
        return Arrays.stream(cls.getDeclaredMethods()).map(Method::getName).anyMatch(name::equals);
    }
}
