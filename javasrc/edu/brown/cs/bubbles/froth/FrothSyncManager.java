/********************************************************************************/
/*                                                                              */
/*              ForthSyncManager.java                                           */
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

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.JPopupMenu;

import org.w3c.dom.Element;

import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardSetup;
import edu.brown.cs.bubbles.bump.BumpClient;
import edu.brown.cs.ivy.xml.IvyXml;

class FrothSyncManager implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private Map<String,DocumentInfo> doc_map;
private Map<File,DocumentStatus> doc_status;
private boolean update_status;


/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothSyncManager()
{
   doc_map = null;
   doc_status = null;
   update_status = true;
   SpecLoader sl = new SpecLoader();
   sl.start();
}



/********************************************************************************/
/*                                                                              */
/*      Access methods                                                          */
/*                                                                              */
/********************************************************************************/

void clearStatus()
{
   update_status = true;
}



/********************************************************************************/
/*                                                                              */
/*      Add buttons for an element based on its status                                             */
/*                                                                              */
/********************************************************************************/

void addButtons(File file,String name,JPopupMenu menu)
{
   if (file == null) return;
   
   BoardLog.logD("FROTH","Add buttons " + name);
   
   checkStatus();
   DocumentStatus ds = doc_status.get(file);
   if (ds == null) return;
   String typ = ds.getType();
   DocumentInfo di = doc_map.get(typ);
   if (di == null) return;
   Set<String> totypes = di.getToTypes();
   Set<String> fromtypes = di.getFromTypes();
   Map<String,Boolean> fnd = new HashMap<>();
   for (DocumentStatus doc : doc_status.values()) {
      if (totypes.contains(doc.getType())) {
         fnd.put(doc.getType(),true);
         if (doc.getUpdatedTime() < ds.getUpdatedTime()) {
            BoardLog.logD("FROTH","Update " + doc.getDocument() + " from " +
                  ds.getDocument());
          }
       }
    }
   for (String ttyp : totypes) {
      if (fnd.get(ttyp) != Boolean.TRUE) {
         BoardLog.logD("FROTH","Create" + ttyp + " from " +
               ds.getDocument());
       }
    }
   fnd.clear();
   for (DocumentStatus doc : doc_status.values()) {
      if (fromtypes.contains(doc.getType())) {
         fnd.put(doc.getType(),true);
         if (doc.getUpdatedTime() < ds.getUpdatedTime()) {
            BoardLog.logD("FROTH","Recreate" + doc.getDocument() + " from " +
                  ds.getDocument());
          }
       }
    }
   for (String ttyp : fromtypes) {
      if (fnd.get(ttyp) != Boolean.TRUE) {
         BoardLog.logD("FROTH","Reverse Create" + ttyp + " from " +
               ds.getDocument());
       }
    }
}



private void checkStatus()
{
   if (update_status || doc_status == null) {
      updateStatus();
    }
}


private void updateStatus()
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



/********************************************************************************/
/*                                                                              */
/*      Load specification data                                                 */
/*                                                                              */
/********************************************************************************/

private class SpecLoader extends Thread {

   SpecLoader() {
      super("LoadFoamSpecification");
    }
   
   @Override public void run() {
       BumpClient bc = BumpClient.getBump();
       bc.waitForIDE(BoardSetup.getSetup());
       loadSpecificationData();
    }
   
}       // end of inner class SpecLoader



private void loadSpecificationData()
{
   Map<String,DocumentInfo> rslt = new HashMap<>();
   
   FrothFactory ff = FrothFactory.getFactory();
   Element qe = ff.sendMessageAndWait("SPECDATA",null,null);
   Element qe1 = IvyXml.getChild(qe,"FOAM");
   Element qe2 = IvyXml.getChild(qe1,"DOCUMENTS");
   for (Element de : IvyXml.children(qe2,"DOCUMENT")) {
      DocumentInfo di = new DocumentInfo(de);
      String typ = di.getType();
      rslt.put(typ,di);
    }
   
   synchronized (this) {
      doc_map = rslt;
      notifyAll();
    }
}



/********************************************************************************/
/*                                                                              */
/*      DocumentInfo -- inforrmation about a type of specification documnent    */
/*                                                                              */
/********************************************************************************/

private class DocumentInfo {
   
   private Element base_xml;
   
   DocumentInfo(Element xml) {
      base_xml = xml;
    }
   
   String getType() { 
      return IvyXml.getAttrString(base_xml,"TYPE"); 
    }
   
   File getFile() {
      BoardSetup bs = BoardSetup.getSetup();
      File ws = new File(bs.getDefaultWorkspace());
      String fnm = IvyXml.getAttrString(base_xml,"NAME");
      fnm = fnm.replace("/",File.separator);
      return new File(ws,fnm);
    }
   
   Set<String> getToTypes() {
      Set<String> typs = new TreeSet<>();
      for (Element telt : IvyXml.children(base_xml,"TO")) {
         String typ = IvyXml.getAttrString(telt,"TYPE");
         typs.add(typ);
       }
      return typs;
    }
   
   Set<String> getFromTypes() {
      Set<String> typs = new TreeSet<>();
      for (DocumentInfo di : doc_map.values()) {
         if (di == this) continue;
         String typ = getType();
         for (Element telt : IvyXml.children(di.base_xml,"TO")) {
            if (IvyXml.getAttrBool(telt,"REVERSIBLE")) {
               if (IvyXml.getAttrString(telt,"TYPE").equals(typ)) {
                  typs.add(di.getType());
                }
             }
          }
       }
      return typs;
    }

}


/********************************************************************************/
/*                                                                              */
/*      Document status -- current document status                              */
/*                                                                              */
/********************************************************************************/

private class DocumentStatus {
   
   private Element base_xml;
   
   DocumentStatus(Element xml) {
      base_xml = xml;
    }
   
   String getDocument() {
      return IvyXml.getAttrString(base_xml,"FILE");
    }
   
   String getFromDocument() {
      return IvyXml.getAttrString(base_xml,"FROM");
    }
   
   long getUpdatedTime() {
      return IvyXml.getAttrLong(base_xml,"TIME");
    }
   
   long getModifiedTime() {
      return IvyXml.getAttrLong(base_xml,"MODIFIED",0);
    }
   
   String getStatus() {
      return IvyXml.getAttrString(base_xml,"STATUS");
    }
   
   String getType() {
      return IvyXml.getAttrString(base_xml,"TYPE");
    }
   
}       // end of inner class DocumentStatus




}       // end of class ForthSyncManager




/* end of ForthSyncManager.java */

