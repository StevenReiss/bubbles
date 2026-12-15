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
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPopupMenu;

import org.w3c.dom.Element;

import edu.brown.cs.bubbles.bass.BassConstants;
import edu.brown.cs.bubbles.bass.BassName;
import edu.brown.cs.bubbles.bass.BassNameBase;
import edu.brown.cs.bubbles.bass.BassConstants.BassUpdatableRepository;
import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardSetup;
import edu.brown.cs.bubbles.buda.BudaBubble;
import edu.brown.cs.bubbles.bump.BumpClient;
import edu.brown.cs.ivy.xml.IvyXml;
import edu.brown.cs.bubbles.bass.BassConstants.BassPopupHandler;

class FrothRepository implements FrothConstants, BassConstants, BassUpdatableRepository, BassPopupHandler
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private List<BassName> all_names;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothRepository()
{
   all_names = null;
   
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

@Override public void addButtons(BudaBubble arg0,Point arg1,JPopupMenu arg2,String arg3,BassName arg4)
{
   // method body goes here
}


@Override public boolean includesRepository(BassRepository br)  
{ 
   return br == this; 
}


/********************************************************************************/
/*                                                                              */
/*      Name for replository item                                               */
/*                                                                              */
/********************************************************************************/

private static class FrothName extends BassNameBase {
   
   private Element base_xml;
   
   FrothName(Element xml) {
      base_xml = xml;
    }
   
   @Override public String getProject() {
      return IvyXml.getAttrString(base_xml,"PROJECT");
    }        
   
   @Override public String getSymbolName()  {
      return IvyXml.getAttrString(base_xml,"FULLNAME");
    }
   
   @Override public String getLocalName() {
      String lnm = IvyXml.getAttrString(base_xml,"LONGNAME");
      String nm = IvyXml.getAttrString(base_xml,"NAME");
      if (lnm == null) return nm;
      return nm + " " + lnm;
    }
   
   @Override public String getParameters()              { return null; }
   
   @Override public String getKey() {
      return "FOAM@" + IvyXml.getAttrString(base_xml,"FULLNAME");
    }
   
   @Override public BassNameType getNameType() {
      return IvyXml.getAttrEnum(base_xml,"BASSTYPE",BassNameType.NONE);
    }
   
   @Override public BudaBubble createBubble()           { return null; }
   
   boolean useAsName() {
      int lvl = IvyXml.getAttrInt(base_xml,"LEVEL");
      if (lvl < 0 || lvl > 2) return false;
      
      if (getNameType() == BassNameType.FOAM_DOCUMENT) {
         return false;
       }
      
      // Only report leaf elements
      if (IvyXml.getChild(base_xml,"ELEMENT") != null) return false;
      
      return true;
    }
   
}


}       // end of class FrothRepository




/* end of FrothRepository.java */

