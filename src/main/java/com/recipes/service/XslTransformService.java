package com.recipes.service;

import net.sf.saxon.s9api.*;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.io.StringWriter;

@Service
public class XslTransformService {

    private final Processor processor = new Processor(false);

    /**
     * Applies recipes.xsl to recipes.xml, passing the user's skill level as a parameter.
     * Returns an HTML fragment (table) ready to be embedded in a Thymeleaf template.
     */
    public String transformRecipes(String xmlFilePath, String userSkillLevel) {
        try {
            InputStream xslStream = getClass().getResourceAsStream("/xsl/recipes.xsl");
            if (xslStream == null) throw new RuntimeException("recipes.xsl not found on classpath");

            XsltCompiler compiler = processor.newXsltCompiler();
            XsltExecutable exec = compiler.compile(new javax.xml.transform.stream.StreamSource(xslStream));
            XsltTransformer transformer = exec.load();

            XdmNode input = processor.newDocumentBuilder().build(new File(xmlFilePath));
            transformer.setInitialContextNode(input);
            transformer.setParameter(new QName("userSkillLevel"), new XdmAtomicValue(userSkillLevel));

            StringWriter sw = new StringWriter();
            Serializer out = processor.newSerializer(sw);
            out.setOutputProperty(Serializer.Property.METHOD, "html");
            out.setOutputProperty(Serializer.Property.OMIT_XML_DECLARATION, "yes");
            transformer.setDestination(out);
            transformer.transform();

            return sw.toString();
        } catch (Exception e) {
            throw new RuntimeException("XSL transform failed: " + e.getMessage(), e);
        }
    }
}
