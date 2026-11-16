package lab.parser;

import lab.model.Planes.Plane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DomPlaneParser implements PlaneParser {
    private static final Logger logger = LoggerFactory.getLogger(DomPlaneParser.class);

    @Override
    public List<Plane> parse(String xmlPath) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler());
            Document document = builder.parse(new File(xmlPath));

            PlaneHandler handler = new PlaneHandler();
            walk(document.getDocumentElement(), handler);

            List<Plane> planes = handler.getPlanes();
            logger.info("DOM parser successfully loaded {} planes.", planes.size());
            return planes;
        } catch (Exception e) {
            logger.error("DOM parsing failed for {}", xmlPath, e);
            return new ArrayList<>();
        }
    }

    private void walk(Node node, PlaneHandler handler) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            handler.handleStart(element.getTagName(), element.getAttribute("id"));
            for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
                walk(child, handler);
            }
            handler.handleEnd(element.getTagName());
        } else if (node.getNodeType() == Node.TEXT_NODE) {
            handler.handleText(node.getNodeValue());
        }
    }
}