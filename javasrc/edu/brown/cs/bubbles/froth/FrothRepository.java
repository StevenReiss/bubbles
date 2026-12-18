/********************************************************************************/
/*                                                                              */
/*              FrothRepository.java                                            */
/*                                                                              */
/*      description of class                                                    */
/*                                                                              */
/********************************************************************************/
/*      Copyright 2011 Brown University -- Steven P. Reiss                    */
/*********************************************************************************
 *  Copyright 2011, Brown University, Providence, RI.                            *
 *                                                                               *
 *                        All Rights Reserved                                    *
 *                                                                               *
 * This program and the accompanying materials are made available under the      *
 * terms of the Eclipse Public License v1.0 which accompanies this distribution, *
 * and is available at                                                           *
 *      http://www.eclipse.org/legal/epl-v10.html                                *
 *                                                                               *
 ********************************************************************************/



package edu.brown.cs.bubbles.froth;

import java.awt.Point;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPopupMenu;
import javax.swing.text.BadLocationException;

import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.w3c.dom.Element;

import edu.brown.cs.bubbles.bass.BassConstants;
import edu.brown.cs.bubbles.bass.BassFactory;
import edu.brown.cs.bubbles.bass.BassName;
import edu.brown.cs.bubbles.bass.BassNameBase;
import edu.brown.cs.bubbles.bass.BassConstants.BassUpdatableRepository;
import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardSetup;
import edu.brown.cs.bubbles.buda.BudaBubble;
import edu.brown.cs.bubbles.bump.BumpClient;
import edu.brown.cs.ivy.file.IvyFile;
import edu.brown.cs.ivy.file.IvyLog;
import edu.brown.cs.ivy.xml.IvyXml;
import edu.brown.cs.bubbles.bass.BassConstants.BassPopupHandler;

class FrothRepository implements FrothConstants, BassConstants,
      BassUpdatableRepository, BassPopupHandler
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private List<BassName> all_names;
private Map<File,FrothDocument> doc_files;
private Map<File,DocumentStatus> doc_status;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothRepository()
{
   all_names = null;
   doc_files = new HashMap<>();
   doc_status = new HashMap<>();
   
   BassFactory.getFactory().addPopupHandler(this);
}



/********************************************************************************/
/*                                                                              */
/*      Handle request for names                                                */
/*                                                                              */
/********************************************************************************/

@Override public Iterable<BassName> getAllNames()
{
   if (all_names == null) {
      reloadRepository();
    }
   
   if (all_names == null) {
      return new ArrayList<>();
    }
   
   return all_names;
}



@Override public void reloadRepository()
{
   BumpClient bc = BumpClient.getBump();
   bc.waitForIDE(BoardSetup.getSetup());
   FrothFactory ff = FrothFactory.getFactory();
   Element names = ff.sendMessageAndWait("HIERARCHY",null,null);
   BoardLog.logD("FROTH","Get names " + IvyXml.convertXmlToString(names));
   all_names = loadNames(names);
}


private List<BassName> loadNames(Element nxml) 
{
   List<BassName> rslt = new ArrayList<>();
   
   addName(nxml,rslt);
   
   return rslt;
}


private void addName(Element xml,List<BassName> rslt)
{
   if (IvyXml.isElement(xml,"ELEMENT")) {
      FrothName fn = new FrothName(xml);
      if (fn.useAsName()) {
         rslt.add(fn);
       }
    }
   
   for (Element cxml : IvyXml.children(xml,"ELEMENT")) {
      addName(cxml,rslt);
    }
}



@Override public boolean isEmpty()
{
   if (all_names == null) {
      getAllNames();
    }
   if (all_names == null) return true;
   return all_names.isEmpty();
}



/********************************************************************************/
/*                                                                              */
/*      Abstract Method Implementations                                         */
/*                                                                              */
/********************************************************************************/

@Override public void addButtons(BudaBubble bb,Point where,JPopupMenu menu,
      String fullname,BassName forname)
{
   if (forname == null) {
      if (fullname.contains(":@#Specification.") && all_names != null) {
         String fn = fullname;
         int idx = fn.indexOf(":");
         fn = fn.substring(idx+1);
         for (BassName bn : all_names) {
            FrothName fr = (FrothName) bn;
            String frnm = fr.getFullName();
            if (frnm.equals(fn)) {
               forname = fr;
               break;
             }
          }
       }
    }
   if (forname instanceof FrothName) {
      FrothName fn = (FrothName) forname;
      File file = fn.getFile();
      if (fn != null) {
         FrothFactory ff = FrothFactory.getFactory();
         FrothSyncManager sm = ff.getSyncManager();
         checkStatus();
         DocumentStatus dsts = doc_status.get(file);
         IvyLog.logD("FROTH","Check status " + dsts);
       }
      BoardLog.logD("FROTH","Add buttons " + fullname);
    }
}


@Override public boolean includesRepository(BassRepository br)  
{ 
   return br == this; 
}



/********************************************************************************/
/*                                                                              */
/*      Maintain documents                                                      */
/*                                                                              */
/********************************************************************************/

private FrothDocument getDocument(File f)
{
   FrothDocument fd = doc_files.get(f);
   if (fd == null) {
      fd = new FrothDocument(RSyntaxTextArea.SYNTAX_STYLE_MARKDOWN);
      try {
         String cnts = IvyFile.loadFile(f);
         fd.insertString(0,cnts,null);
       }
      catch (Exception e) {
         BoardLog.logE("FROTH","Problem reading " + f,e);
         return null;
       }
      doc_files.put(f,fd);
    }
   
   return fd;
}


/********************************************************************************/
/*                                                                              */
/*      Determine what needs to be done and what can be done                    */
/*                                                                              */
/********************************************************************************/

private void checkStatus()
{
   FrothFactory ff = FrothFactory.getFactory();
   Element sts = ff.sendMessageAndWait("STATUS",null,null);
   Map<File,DocumentStatus> rslt = new HashMap<>();
   for (Element dxml : IvyXml.children(sts,"DOCUMENT")) {
      DocumentStatus dsts = new DocumentStatus(dxml);
      File f1 = new File(dsts.getDocument());
      rslt.put(f1,dsts);
    }
   doc_status = rslt;
}


private class DocumentStatus {
   
   private String for_document;
   private String from_document;
   private long updated_time;
   private long modified_time;
   private String cur_status;
   
   DocumentStatus(Element xml) {
      for_document = IvyXml.getAttrString(xml,"FILE");
      from_document = IvyXml.getAttrString(xml,"FROM");
      updated_time = IvyXml.getAttrLong(xml,"TIME");
      modified_time = IvyXml.getAttrLong(xml,"MODIFIED",0);
      cur_status = IvyXml.getAttrString(xml,"STATUS");
    }
   
   String getDocument()                 { return for_document; }
   String getFromDocument()             { return from_document; }
   long getUpdatedTime()                { return updated_time; }
   long getModifiedTime()               { return modified_time; }
   String getStatus()                   { return cur_status; }
   
}       // end of inner class DocumentStatus




/********************************************************************************/
/*                                                                              */
/*      Name for replository item                                               */
/*                                                                              */
/********************************************************************************/

private class FrothName extends BassNameBase {
   
   private Element base_xml;
   private boolean make_single;
   FrothName(Element xml) {
      base_xml = xml;
      make_single = useAsSingle();
    }
   
   @Override public String getProject() {
      return IvyXml.getAttrString(base_xml,"PROJECT");
    }        
   
   @Override public String getSymbolName()  {
      String fn = IvyXml.getAttrString(base_xml,"FULLNAME");
      if (make_single) {
         fn += "." + getLocalName();
       }
      return fn;
    }
   
   @Override public String getLocalName() {
      if (make_single) {
         int lvl = getLevel();
         if (lvl == 0) return "< FILE >";
         else return "< SECTION >";
       }
      String lnm = IvyXml.getAttrString(base_xml,"LONGNAME");
      String nm = IvyXml.getAttrString(base_xml,"NAME");
      int idx = nm.lastIndexOf(".");
      if (idx > 0) nm = nm.substring(idx+1);
      if (lnm == null || lnm.isBlank()) return nm;
      return nm + " " + lnm;
    }
   
   @Override public String getParameters()              { return null; }
   
   @Override public String getKey() {
      return "FOAM@" + IvyXml.getAttrString(base_xml,"FULLNAME");
    }
   
   @Override public BassNameType getNameType() {
      return IvyXml.getAttrEnum(base_xml,"BASSTYPE",BassNameType.NONE);
    }
   
   @Override public BudaBubble createBubble() { 
      BoardLog.logD("FROTH","Create bubble " + getLocalName());
      
      String fnm = IvyXml.getAttrString(base_xml,"FILE");
      if (fnm == null) return null;
      File f = new File(fnm);
      
      switch (getNameType()) {
         case FOAM_ARCHITECTURE :
         case FOAM_DESCRIPTION :
         case FOAM_OVERVIEW :
            FrothDocument fd = getDocument(f);
            RSyntaxDocument ta = fd;
            if (getLevel() > 1) {
               int sl = IvyXml.getAttrInt(base_xml,"STARTLINE");
               int el = IvyXml.getAttrInt(base_xml,"ENDLINE");
               try {
                  FrothSectionContent sc = new FrothSectionContent(fd,
                        sl,el);
                  ta = new FrothSubDocument(fd,sc);
                }
               catch (BadLocationException e) {
                  BoardLog.logE("FROTH","Problem with section bounds",e);
                }
               // create subsection
             }
            if (ta == null) return null;
            FrothMDEditor me = new FrothMDEditor(ta);
            return me;
       }
      return null; 
    }
   
   int getLevel() {
      return IvyXml.getAttrInt(base_xml,"LEVEL");
    }
   
   File getFile() {
      String fnm = IvyXml.getAttrString(base_xml,"FILE");
      if (fnm == null) return null;
      return new File(fnm);
    }
   
   @Override public String getFullName() {
      return IvyXml.getAttrString(base_xml,"FULLNAME");
    }
   
   
   boolean useAsName() {
      int lvl = getLevel();
      if (lvl < 0 || lvl > 2) return false;
      
      if (getNameType() == BassNameType.FOAM_DOCUMENT) {
         File f = getFile();
         if (f == null || f.isDirectory()) return false;
       }
      
      return true;
    }
   
   boolean useAsSingle() {
      if (IvyXml.getChild(base_xml,"ELEMENT") != null) return true;
      return false;
    }
   
}


}       // end of class FrothRepository




/* end of FrothRepository.java */

