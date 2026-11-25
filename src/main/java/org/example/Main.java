package org.example;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

public class Main {

    private static Document doc = null;
    private static HashMap<String,String> families = new HashMap<>();
    public static void main(String[] args) {


        args = new String[]{
                "src/files/saft.xml"//InputSaftFile
                ,"src/files/categories.csv"//InputFamiliesFile
                //,"-o"//OutputSaftPath
                //,"src/files2.xml"//OutputSaftPath
                //,"-n"//OutputFileName
                //,"saft3"//OutputFileName
                //,"-a"//Appendtext
                //,"fami"//Appendtext
        };


        if (args.length <2){
            System.out.println("Usage : java Main <input-SAFT-file> <input-Families-file> -o [output-SAFT-path] -n [output-SAFT-name] -a [append-text");
            return;
        }
        String inputSaftPath = args[0];
        String inputFamiliesPath = args[1];
        String outputSaftPath = null;
        String outputFileName = null;
        String appendText = null;

        for (int i = 2; i < args.length; i+=2) {
            switch (args[i]){
                case "-o":
                    if (args[i+1].startsWith("-") || args[i+1].isEmpty()){
                        System.out.println("Usage : java Main <input-SAFT-file> <input-Families-file> -o [output-SAFT-path] -n [output-SAFT-name] -a [append-text");
                        return;
                    }else{
                        outputSaftPath = args[i+1];
                    }
                    break;
                case "-n":
                    if (args[i+1].startsWith("-") || args[i+1].isEmpty()){
                        System.out.println("Usage : java Main <input-SAFT-file> <input-Families-file> -o [output-SAFT-path] -n [output-SAFT-name] -a [append-text");
                        return;
                    }else{
                        outputFileName = args[i+1];
                    }
                    break;
                case "-a":
                    if (args[i+1].startsWith("-") || args[i+1].isEmpty()){
                        System.out.println("Usage : java Main <input-SAFT-file> <input-Families-file> -o [output-SAFT-path] -n [output-SAFT-name] -a [append-text");
                        return;
                    }else{
                        appendText = args[i+1];
                    }
                    break;
                default:
                    System.out.println("Usage : java Main <input-SAFT-file> <input-Families-file> -o [output-SAFT-path] -n [output-SAFT-name] -a [append-text");
                    return;
            }
        }

        File inputFile = new File(inputSaftPath);
        File inputFamiliesFile = new File(inputFamiliesPath);
        File outputFile;
            
        //Checking SAF-T File
            if (!inputFile.exists()) {
                System.out.println("Can't find SAF-T file: " + inputSaftPath);
                return;
            } else if (!inputFile.getName().endsWith(".xml")) {
                System.out.println("SAF-T file not correct: " + inputSaftPath);
                return;
            }

        //Checking Families File
            if (!inputFamiliesFile.exists()) {
                System.out.println("Can't find families file: " + inputFamiliesPath);
                return;
            }else if (!inputFamiliesFile.getName().endsWith(".csv")) {
                System.out.println("Families file not correct: " + inputFamiliesPath);
            }

        //Checking output path
            if (outputSaftPath == null) {
                System.out.println("Output SAF-T directory not specified, using input SAF-T directory.");
                outputFile = new File(inputFile.getParent());
                System.out.println("Output SAF-T directory: " + outputFile.getPath());
            }else {
                outputFile = new File(outputSaftPath);
                if (!outputFile.exists()) {
                    System.out.println("Output directory doesn't exist, will be created.");
                    if (outputFile.mkdirs()) {
                        System.out.println("Output directory created.");
                    } else {
                        System.out.println("Output directory could not be created.");
                        return;
                    }
                } else if (outputFile.exists() && !outputFile.isDirectory()) {
                    System.out.println("Output path not a directory");
                    return;
                }
            }
        //User Info

            if (appendText == null) {
                System.out.println("No append text specified, appending the default text (families).");
                appendText = "families";
            }

            if (outputFileName == null) {
                System.out.println("No output file name specified, appending the old file name.");

                String inputFileName = inputFile.getName().substring(0, inputFile.getName().lastIndexOf("."));
                outputFile = new File(outputFile.getPath() + "/" + inputFileName + "_" + appendText+".xml");
                /*                if (appendText == null) {
                    System.out.println("No append text specified, appending the default text.");
                    String outputPath = inputFile.getPath().substring(0, inputFile.getPath().lastIndexOf("."));
                    outputPath += "_families.xml";
                    outputFile = new File(outputPath);
                }else {
                    String outputPath = inputFile.getPath().substring(0, inputFile.getPath().lastIndexOf("."));
                    outputPath += "_"+appendText+".xml";
                    outputFile = new File(outputPath);
                }
                System.out.println("New Output File Name: " + outputFile.getPath());*/
            }else {
                outputFile = new File(outputFile.getPath() + "/" +outputFileName + "_"+appendText+".xml");
            }

/*
            if (outputSaftPath.isEmpty()) {
                outputSaftPath = inputFile.getPath()
                System.out.println("No output path specified");
                System.out.println("Using default output path: " + outputSaftPath);
            }
*/

        try {
            loadDocument(inputFile);
            readCategories(inputFamiliesFile);
            printCategories();
            printDocument();
            addFamilies();
            saveDomToFile(doc, outputFile);
        } catch (ParserConfigurationException | IOException | SAXException | CsvValidationException |
                 TransformerException e) {
            System.out.println(e.getMessage());
            throw new RuntimeException(e);
        }
    }


    private static void loadDocument(File file) throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        doc = builder.parse(file);
        doc.getDocumentElement().normalize();
    }

    private static void printDocument() {
        NodeList nodeList = doc.getElementsByTagName("Product");
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            NodeList childNodes = node.getChildNodes();
            for (int j = 0; j < childNodes.getLength(); j++) {
                if (childNodes.item(j).getNodeName().equals("ProductDescription")) {
                    System.out.println("Product Description: " + childNodes.item(j).getChildNodes().item(0).getNodeValue());
                } else if (childNodes.item(j).getNodeName().equals("ProductNumberCode")) {
                    System.out.println("Product Number Code: " + childNodes.item(j).getChildNodes().item(0).getNodeValue());
                }
            }
            System.out.println("___________");
        }
    }

    private static void addFamilies() {
        NodeList nodeList = doc.getElementsByTagName("Product");
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            NodeList childNodes = node.getChildNodes();
            String productNumberCode = null;
            Node nextNode= null;
            for (int j = 0; j < childNodes.getLength(); j++) {
                    if (childNodes.item(j).getNodeName().equals("ProductNumberCode")) {
                    productNumberCode = childNodes.item(j).getChildNodes().item(0).getNodeValue();
                } else if (childNodes.item(j).getNodeName().equals("ProductDescription")) {
                        nextNode = childNodes.item(j);
                    }
            }
            String familyName = families.get(productNumberCode);
            if (productNumberCode != null && familyName != null && !familyName.isEmpty()) {
                Element family = doc.createElement("ProductGroup");
                family.appendChild(doc.createTextNode(familyName));
                nodeList.item(i).insertBefore(family, nextNode);
            }
        }
    }

    private static void saveDomToFile(Document document,File file) throws TransformerException {

        DOMSource dom = new DOMSource(document);
        Transformer transformer = TransformerFactory.newInstance()
                .newTransformer();

        StreamResult result = new StreamResult(file);
        transformer.transform(dom, result);
    }

    private static void printDom(Document document) throws Exception{
        DOMSource dom = new DOMSource(document);
        Transformer transformer = TransformerFactory.newInstance()
                .newTransformer();

        transformer.transform(dom, new StreamResult(System.out));
    }

    private static void readCategories(File file) throws IOException, CsvValidationException {

            CSVReader csvReader = new CSVReader(new FileReader(file));
            String[] values = null;
            boolean firstLine = true;
            while ((values = csvReader.readNext()) != null) {
                if (!firstLine) {
                    families.put(values[3], values[1]);

                }else{
                    firstLine = false;
                }
            }
    }

    private static void printCategories() {
        for (String key : families.keySet()) {
            System.out.println(key + " : " + families.get(key));
        }
        System.out.println("--------------");
        for (String key : families.keySet()) {
            String familyName = families.get(key);
            if (familyName != null && !familyName.isEmpty()) {
                System.out.println(key + " : " + familyName);
            }
        }

    }
}