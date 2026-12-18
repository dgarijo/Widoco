/*
 * Copyright 2017 Daniel Garijo
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

/**
 * This class tests a set of ontologies that are in the JAR/testOntologies folder.
 * The purpose of this test is not to see if the documentation is right, just checks
 * if it is generated.
 * Note that the ontologies won't be saved, as I am NOT loading their models
 */
package widoco;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import static org.junit.Assert.*;

/**
 *
 * @author dgarijo
 */
public class CreateDocInThreadTest {
    Configuration c;
    static String docUri = "myDoc";
    
    public CreateDocInThreadTest() { 
        c = new Configuration();
        //set up where the files will be written. Otherwise, an error will be produced
        c.setDocumentationURI(docUri);
        c.setOverwriteAll(true);
    }

    @org.junit.Test
    public void generatedIndexesIncludeLocalRenderingScripts() throws Exception {
        c.setFromFile(true);
        c.setOntologyPath("test/observation.owl");
        WidocoUtils.loadModelToDocument(c);
        for (boolean unified : new boolean[] {false, true}) {
            Path output = Path.of(docUri, unified ? "unified" : "split");
            Path page = c.getMainOntology().isHashOntology() ? output : output.resolve("doc");
            Path mermaid = page.resolve("resources/mermaid.min.js");
            c.setIncludeAllSectionsInOneDocument(unified);
            c.setAbstractSection("A **Markdown** description mentioning Mermaid.");
            CreateResources.generateDocumentation(output.toString(), c, c.getTmpFile());
            Document index = Jsoup.parse(Files.readString(page.resolve("index-en.html")));
            assertFalse(index.select("script[src=resources/documentation.min.js]").isEmpty());
            for (Element script : index.select("script[src]")) {
                String src = script.attr("src");
                assertTrue("Missing local script: " + src, Files.isRegularFile(page.resolve(src)));
            }
            assertFalse(Files.exists(mermaid));

            String fence = unified ? "~~~" : "```";
            c.setAbstractSection(fence + " mermaid\nflowchart LR\nA --> B\n" + fence);
            CreateResources.generateDocumentation(output.toString(), c, c.getTmpFile());
            assertTrue(Files.isRegularFile(mermaid));

            c.setAbstractSection("Plain text");
            c.setCurrentLanguage("fr");
            CreateResources.generateDocumentation(output.toString(), c, c.getTmpFile());
            assertTrue("English still needs the shared renderer", Files.isRegularFile(mermaid));
            c.setCurrentLanguage("en");
            CreateResources.generateDocumentation(output.toString(), c, c.getTmpFile());
            assertFalse("The last diagram was removed", Files.exists(mermaid));
        }
    }
    
    @BeforeClass
    public static void setUpClass() {
        
    }
    
    @AfterClass
    public static void tearDownClass() {
        deleteFiles(new File (docUri));
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
        deleteFiles(c.getTmpFile());
    }
    
    private static void deleteFiles(File folder){
        if (folder == null || !folder.exists()) {
            return;
        }
        String[]entries = folder.list();
        if (entries == null) {
            return; // folder does not exist (or is not a directory): nothing to delete
        }
        for(String s: entries){
            File currentFile = new File(folder.getPath(),s);
            if(currentFile.isDirectory()){
                deleteFiles(currentFile);
            }
            else{
                currentFile.delete();
            }
        }
        folder.delete();
    }
    
    /**
     * Test ontology in TTL. BNE
     */
    @org.junit.Test
    public void testOntoInTTL() {
        System.out.println("Testing Ontology: BNE");
        try{
            String pathToOnto = "test" + File.separator + "bne.ttl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }
    
    /**
     * Test an OWL ontology. coil.owl
     */
    @org.junit.Test
    public void testOntoOWLXML() {
        System.out.println("Testing Ontology: coil.owl");
        try{
            String pathToOnto = "test" + File.separator + "coil.owl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }

    /**
     * Testing a small ontology observation.owl
     */
    @org.junit.Test
    public void testOntologySmall() {
        System.out.println("Testing Ontology: observation.owl");
        try{
            String pathToOnto = "test" + File.separator + "observation.owl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }
    
    /**
     * Testing a medium  sized ontology: otalex.owl
     */
    @org.junit.Test
    public void testOntologyMedium() {
        System.out.println("Testing Ontology: otalex.owl");
        try{
            String pathToOnto = "test" + File.separator + "otalex.owl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }
    
    
    /**
     * Test if an ontology can be created from a URL. 
     * Test ontology: PROV-O
     */
    @org.junit.Test
    public void testOntologyFromURL() {
        System.out.println("Testing Ontology: prov-o");
        try{
            String pathToOnto = "http://www.w3.org/ns/prov-o";
            String aux = c.getTmpFile().getAbsolutePath()+File.separator+"auxOntology";
            c.setFromFile(false);
            this.c.setOntologyURI(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            this.c.setOntologyPath(aux);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }

    /**
     * Test to see if the metadata is correctly gathered in:
     * 1) Direct annotations
     * 2) Blank nodes
     * 3) Entities described with URIs locally
     * The test uses an ontology which has 3 creators, each described with one of the methods above.
     */
    @org.junit.Test
    public void testAnnotationsInOntology() {
        try {
            String pathToOnto = "test" + File.separator + "example_annotated.owl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            if(c.getMainOntology().getCreators().size()!=3){
                fail("Could not extract all three creators");
            }
            //not needed, but added for consistency with the other tests.
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running the test: " +e.getMessage());
        }
    }

    /**
     * Test to see if the metadata is correctly gathered for the following properties:
     * Abstract, description, title, creator, created, license, namespace prefix, namespaceURI, citation,
     * backwardCompatibility, prior version, source, see also, fundedBy,
     * introduction, rdfxml serialization, version info
     */
    @org.junit.Test
    public void testAdvancedAnnotationsInOntology() {
        try {
            String pathToOnto = "test" + File.separator + "example_test.owl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            if(c.getAbstractSection().isEmpty()){
                fail("Could not extract abstract");
            }
            if(c.getMainOntology().getDescription().isEmpty()){
                fail("Could not extract description");
            }
            if(c.getMainOntology().getTitle().isEmpty()){
                fail("Could not extract title");
            }
            if(c.getMainOntology().getCreators().size()!=1){
                fail("Could not extract creator");
            }
            if(c.getMainOntology().getNamespaceURI().isEmpty()){
                fail("Could not extract ns URI");
            }
            if(c.getMainOntology().getNamespacePrefix().isEmpty()){
                fail("Could not extract prefix");
            }
            if(c.getMainOntology().getCiteAs().isEmpty()){
                fail("Could not extract citation");
            }
            if(c.getMainOntology().getBackwardsCompatibleWith().isEmpty()){
                fail("Could not extract backward compatibility");
            }
            if(c.getMainOntology().getPreviousVersion().isEmpty()){
                fail("Could not extract previous version");
            }
            if(c.getMainOntology().getSources().isEmpty()){
                fail("Could not extract sources");
            }
            if(c.getMainOntology().getSeeAlso().isEmpty()){
                fail("Could not extract seeAlso");
            }
            if(c.getMainOntology().getFunders().isEmpty()){
                fail("Could not extract funders");
            }
            if(c.getIntroText().isEmpty()){
                fail("Could not extract intro");
            }
            if(!c.getMainOntology().getSerializations().get(Constants.RDF_XML).contains("example.org")){
                fail("Could not extract rdf/xml serialization properly");
            }
            if(c.getMainOntology().getRevision().isEmpty()){
                fail("Could not extract revision");
            }
            //not needed, but added for consistency with the other tests.
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running the test: " +e.getMessage());
        }
    }

    /**
     * Test to see if annotation properties that document the ontology and also are extended in the ontology itself
     * are being recognized.
     * Issue 530 (https://github.com/dgarijo/Widoco/issues/530)
     */
    @org.junit.Test
    public void testIssue530() {
        try {
            String pathToOnto = "test" + File.separator + "medatatestont.ttl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            //title is the property being extended
            if(c.getMainOntology().getTitle().isEmpty()){
                fail("Could not extract title!");
            }
            //not needed, but added for consistency with the other tests.
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running the test: " +e.getMessage());
        }
    }

    /**
     * Test to check if after the -noPlaceHolder flag is used, but the ontology has a custom intro
     * the custom introduction annotation works correctly.
     * Reference: https://github.com/dgarijo/Widoco/issues/658
     */
    @org.junit.Test
    public void testIssue658() {
        try {
            String pathToOnto = "test" + File.separator + "medatatestont.ttl";
            c.setFromFile(true);
            //emulating the flag "-noPlaceHolder"
            c.setIncludeIntroduction(false);
            c.setIncludeAbstract(false);
            c.setIncludeDescription(false);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            //not needed, but added for consistency with the other tests.
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
            //read from myDoc/doc/sections/introduction.html
            String result = WidocoUtils.readExternalResource("myDoc/doc/sections/introduction-en.html");
            assertTrue(result.contains("This is an intro"));
        }catch(Exception e){
            fail("Error while running the test: " +e.getMessage());
        }
    }
//    
    /**
     * This is a test to see if a big ontology works (several MB)
     * To be tested only on releases. IFC4_ADD1 ontology (that is why it is commented)
     */
//    @org.junit.Test
//    public void testBigOntology() {
//        System.out.println("Testing Ontology: IFC4_ADD1.ttl");
//        try{
//            String pathToOnto = "test" + File.separator + "IFC4_ADD1.ttl";
//            c.setFromFile(true);
//            this.c.setOntologyPath(pathToOnto);
            //read the model from file
//            WidocoUtils.loadModelToDocument(c);
//            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
//        }catch(Exception e){
//            fail("Error while running test "+e.getMessage());
//        }
//    }
    
     /**
     * An ontology written in a language that is NOT English: geolinkeddata.owl
     * This ontology is an ontology network 
     * (needs internet connection to work)
     * 
     * TEST COMMENTED OUT BECAUSE IMPORTING THE ONTOLOGIES IS SLOW
     
    @org.junit.Test
    public void testOntologyInLanguage() {
        System.out.println("Testing Ontology: geolinkeddata.owl");
        try{
            String pathToOnto = "test" + File.separator + "geolinkeddata.owl";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }*/
    /**
     * Testing an ontology with SWRL rules (issue
     */
    @org.junit.Test
    public void testOntologyWithSWRLRules() {
        System.out.println("Testing Ontology: PAC2_EX2_RDF.rdf");
        try{
            String pathToOnto = "test" + File.separator + "PAC2_EX2_RDF.rdf";
            c.setFromFile(true);
            this.c.setOntologyPath(pathToOnto);
            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
        }catch(Exception e){
            fail("Error while running test "+e.getMessage());
        }
    }
    
    /**
     * Test to check that the namespace declarations table is generated
     * even when -getOntologyMetadata is used.
     * Reference: https://github.com/dgarijo/Widoco/issues/708
     */
    @org.junit.Test
    public void testIssue708() {
        try {
            String pathToOnto = "test" + File.separator + "without_namespaces.ttl";
            c.setFromFile(true);
            c.setOntologyPath(pathToOnto);
            c.setIncludeAllSectionsInOneDocument(true);

            //read the model from file
            WidocoUtils.loadModelToDocument(c);
            //simulate -getOntologyMetadata
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            c.loadNamespaceDeclarations(c.getMainOntology().getOWLAPIModel());
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
            String documentationFolder = c.getDocumentationURI();
            if (!c.getMainOntology().isHashOntology()) {
                documentationFolder += File.separator + "doc";
            }

            File index = new File(
                    documentationFolder,
                    "index-" + c.getCurrentLanguage() + ".html"
            );
            assertTrue("Documentation index was not generated: " + index, index.isFile());

            String result = WidocoUtils.readExternalResource(index.getPath());
            assertTrue(
                    "Namespace declarations table is missing",
                    result.contains("namespacedeclarations")
        );
        } catch (Exception e) {
            fail("Error while running the test: " + e.getMessage());
        }
    }

    /**
     * Test to check that an agent declared with several properties (here dct:creator and
     * s:creator pointing to the same IRI) is only listed once.
     * Reference: https://github.com/dgarijo/Widoco/issues/727
     */
    @org.junit.Test
    public void testIssue727Simple() {
        try {
            c.setFromFile(true);
            this.c.setOntologyPath("test" + File.separator + "wfrun.ttl");
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            assertEquals("The same creator was listed more than once",
                    1, c.getMainOntology().getCreators().size());
            assertEquals("Workflow Run Crate task force",
                    c.getMainOntology().getCreators().get(0).getName());
        } catch (Exception e) {
            fail("Error while running the test: " + e.getMessage());
        }
    }
  
    /**
     * Test to check that the JSON-LD metadata uses schema:datePublished (and not the
     * non-existing dateReleased).
     * Reference: https://github.com/dgarijo/Widoco/issues/732
     */
    @org.junit.Test
    public void testIssue732() {
        try {
            c.setFromFile(true);
            this.c.setOntologyPath("test" + File.separator + "bne.ttl");
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            String jsonld = Constants.getJSONLDSnippet(c);
            assertTrue("datePublished not found in the JSON-LD", jsonld.contains("\"datePublished\""));
            assertFalse("dateReleased should not be used", jsonld.contains("dateReleased"));
        } catch (Exception e) {
            fail("Error while running the test: " + e.getMessage());
        }
    }

    /**
     * Test that a user-provided XSLT module (-customXSLT) injects extra content
     * in the class descriptions, with the IRI of each class substituted.
     * Reference: https://github.com/dgarijo/Widoco/issues/812
     */
    @org.junit.Test
    public void testIssue812CustomModule() {
        try {
            c.setFromFile(true);
            c.setCustomXslt("test" + File.separator + "custom_module_test.xsl");
            this.c.setOntologyPath("test" + File.separator + "bne.ttl");
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
            String crossref = WidocoUtils.readExternalResource("myDoc" + File.separator + "doc"
                    + File.separator + "sections" + File.separator
                    + "crossref-" + c.getCurrentLanguage() + ".html");
            assertFalse("crossref section could not be read (empty)", crossref.isEmpty());
            assertTrue("Custom module content was not injected in the class descriptions",
                    crossref.contains("custom812"));
            assertTrue("The class IRI was not substituted in the custom content",
                    crossref.contains("IRI=http://datos.bne.es/def/C1001"));
        } catch (Exception e) {
            fail("Error while running the test: " + e.getMessage());
        }
    }


    /**
     * Test that when the -customXSLT flag is NOT provided, the default empty
     * module does not alter the class descriptions: the output must keep the
     * previous behavior (issue 812).
     * Reference: https://github.com/dgarijo/Widoco/issues/812
     */
    @org.junit.Test
    public void testIssue812DefaultOutput() {
        try {
            c.setFromFile(true);
            this.c.setOntologyPath("test" + File.separator + "bne.ttl");
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
            String crossref = WidocoUtils.readExternalResource("myDoc" + File.separator + "doc"
                    + File.separator + "sections" + File.separator
                    + "crossref-" + c.getCurrentLanguage() + ".html");
            assertFalse("crossref section could not be read (empty)", crossref.isEmpty());
            assertFalse("The default empty module should not inject any content",
                    crossref.contains("IRI="));
        } catch (Exception e) {
            fail("Error while running the test: " + e.getMessage());
        }
    }


    /**
     * Test that providing a non-existent path with -customXSLT fails with a
     * clear error message instead of silently ignoring the flag.
     * Reference: https://github.com/dgarijo/Widoco/issues/812
     */
    @org.junit.Test
    public void testIssue812MissingFile() {
        try {
            c.setFromFile(true);
            c.setCustomXslt("test" + File.separator + "this_module_does_not_exist.xsl");
            this.c.setOntologyPath("test" + File.separator + "bne.ttl");
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
            fail("An exception was expected when the custom XSLT module does not exist");
        } catch (Exception e) {
            assertTrue("Unexpected error message: " + e.getMessage(),
                    String.valueOf(e.getMessage()).contains("Custom XSLT module not found"));
        }
    }

    /**
     * Test that a custom XSLT module that does not define the required
     * get.custom.class.content template fails with a clear error message
     * instead of a runtime Saxon error.
     * Reference: https://github.com/dgarijo/Widoco/issues/812
     */
    @org.junit.Test
    public void testIssue812NoTemplate() {
        try {
            c.setFromFile(true);
            c.setCustomXslt("test" + File.separator + "custom_module_no_template.xsl");
            this.c.setOntologyPath("test" + File.separator + "bne.ttl");
            WidocoUtils.loadModelToDocument(c);
            CreateResources.generateDocumentation(c.getDocumentationURI(), c, c.getTmpFile());
            fail("An exception was expected when the module lacks the get.custom.class.content template");
        } catch (Exception e) {
            assertTrue("Unexpected error message: " + e.getMessage(),
                    String.valueOf(e.getMessage()).contains("must define the template"));
        }
    }
    
    /**
     * Dates must be mapped 1:1 (created / modified / issued).
     * Reference: https://github.com/dgarijo/Widoco/issues/757
     */
    @org.junit.Test
    public void testIssue757() {
        try {
            c.setFromFile(true);
            this.c.setOntologyPath("test" + File.separator + "test_dates_757.ttl");
            WidocoUtils.loadModelToDocument(c);
            c.loadPropertiesFromOntology(c.getMainOntology().getOWLAPIModel());
            // fixture: created=2022-02-22, modified=2025-03-10, issued=2024-06-15

            Properties l = new Properties();
            l.load(getClass().getResourceAsStream("/widoco/en.properties"));

            // "Release:" use modified (fallback created)
            String head = Constants.getHeadSection(c, l);
            assertTrue(head.contains("<h2>Release: 2025-03-10</h2>"));
            assertFalse(head.contains("2022-02-22"));

            // prov:wasGeneratedAt use modified
            String provrdf = Constants.getProvenanceRDF(c);
            assertTrue(provrdf.contains("prov:wasGeneratedAt \"2025-03-10\";"));
            assertFalse(provrdf.contains("2022-02-22"));

            // "generated at" use modified y el </li> is closed
            String provhtml = Constants.getProvenanceHtml(c, l);
            assertTrue(provhtml.contains("The documentation was generated at 2025-03-10</li>"));
            assertFalse(provhtml.contains("2022-02-22"));

            // datePublished uses issued (schema.org: publication date), fallback created
            // TODO(#757): if dani prefers modified here, change is one line.
            String jsonld = Constants.getJSONLDSnippet(c);
            assertTrue(jsonld.contains("\"datePublished\":\"2024-06-15\""));
        } catch (Exception e) {
            fail("Error while running the test: " + e.getMessage());
        }
    }
}
