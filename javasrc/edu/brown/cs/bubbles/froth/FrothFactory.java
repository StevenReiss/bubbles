/********************************************************************************/
/*                                                                              */
/*              FrothFactory.java                                               */
/*                                                                              */
/*      Factory for FROTH: Bubbles interface to FOAM for AI-based design        */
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

import org.w3c.dom.Element;

import edu.brown.cs.bubbles.bass.BassFactory;
import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardSetup;
import edu.brown.cs.bubbles.board.BoardConstants.BoardLanguage;
import edu.brown.cs.bubbles.buda.BudaConstants;
import edu.brown.cs.bubbles.buda.BudaRoot;
import edu.brown.cs.bubbles.buda.BudaConstants.BudaFileHandler;
import edu.brown.cs.ivy.file.IvyLog;
import edu.brown.cs.ivy.mint.MintArguments;
import edu.brown.cs.ivy.mint.MintConstants;
import edu.brown.cs.ivy.mint.MintControl;
import edu.brown.cs.ivy.mint.MintDefaultReply;
import edu.brown.cs.ivy.mint.MintHandler;
import edu.brown.cs.ivy.mint.MintMessage;
import edu.brown.cs.ivy.xml.IvyXml;
import edu.brown.cs.ivy.xml.IvyXmlWriter;
import edu.brown.cs.ivy.mint.MintConstants.CommandArgs;

public final class FrothFactory implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private FrothSyncManager sync_manager;
private FrothRepository froth_repo;

private static FrothFactory the_factory = null;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/


public static synchronized FrothFactory getFactory()
{ 
   if (the_factory == null) {
      the_factory = new FrothFactory();
    }
   return the_factory;
}


private FrothFactory()
{
   BoardSetup bs = BoardSetup.getSetup();
   if (bs.getLanguage() != BoardLanguage.FOAM) return;
   
   sync_manager = new FrothSyncManager();
   
   MintControl mc = bs.getMintControl(); 
   mc.register("<FOAMREPLY RID='_VAR_0' />",new FoamReplyHandler());
   mc.register("<FOAMEXEC DO='_VAR_0' />",new FoamMessageHandler());
   
   froth_repo = new FrothRepository();
   BassFactory.registerRepository(
         BudaConstants.SearchType.SEARCH_CODE,froth_repo);
   BassFactory.registerRepository(
         BudaConstants.SearchType.SEARCH_EXPLORER,froth_repo); 
   BassFactory.addFlagChecker(froth_repo);
   
   BudaRoot.addFileHandler(new FrothFileHandler());
}



/********************************************************************************/
/*                                                                              */
/*      Initialization methods                                                  */
/*                                                                              */
/********************************************************************************/

public static void setup()
{
   BoardLog.logD("FROTH","Setup called");
   
   BoardSetup bs = BoardSetup.getSetup();
   if (bs.getLanguage() != BoardLanguage.FOAM) return;
}



public static void initialize(BudaRoot root)
{
   BoardLog.logD("Froth","Initialize called");
   
   BoardSetup bs = BoardSetup.getSetup();
   if (bs.getLanguage() != BoardLanguage.FOAM) return;
   
   // BudaRoot.addBubbleConfigurator("FROTH",new FrothConfiguator());
   // BudaRoot.registerNewButton(...)
   
   FrothFactory ff = getFactory();
   BassFactory.registerRepository(
         BudaConstants.SearchType.SEARCH_CODE,ff.froth_repo);
   BassFactory.registerRepository(
         BudaConstants.SearchType.SEARCH_EXPLORER,ff.froth_repo); 
}



/********************************************************************************/
/*                                                                              */
/*      Access methods                                                          */
/*                                                                              */
/********************************************************************************/

FrothSyncManager getSyncManager()
{
   return sync_manager;
}


/********************************************************************************/
/*                                                                              */
/*      Message methods                                                         */
/*                                                                              */
/********************************************************************************/

void sendMessage(String cmd,CommandArgs args,String cnts)
{
   BoardSetup bs = BoardSetup.getSetup();
   MintControl mc = bs.getMintControl();  
   
   String msg = getMessage(cmd,args,cnts);
   
   IvyLog.logD("FROTH","Sending message: " + msg);
   
   mc.send(msg);
}



Element sendMessageAndWait(String cmd,CommandArgs args,String cnts)
{
   BoardSetup bs = BoardSetup.getSetup();
   MintControl mc = bs.getMintControl();  
   
   String msg = getMessage(cmd,args,cnts);
   BoardLog.logD("FROTH","Sending message: " + msg);
   
   MintDefaultReply rply = new MintDefaultReply();
   
   mc.send(msg,rply,MintConstants.MINT_MSG_FIRST_NON_NULL);
   
   Element rslt = rply.waitForXml();
   
   BoardLog.logD("FROTH","Reply from FOAM " + cmd + ": " + 
         IvyXml.convertXmlToString(rslt));
   
   return rslt;
}


private String getMessage(String typ,CommandArgs args,String cnts)
{
   StringBuffer buf = new StringBuffer();
   if (args == null) args = new CommandArgs();
   args.put("DO",typ);
   
   buf.append("<FOAM ");
   args.toFields(buf);
   if (cnts != null) {
      buf.append(">");
      buf.append(cnts);
      buf.append("</FOAM>");
    } 
   else {
      buf.append("/>");
    } 
   
   return buf.toString();
}



/********************************************************************************/
/*                                                                              */
/*      Handle file requests                                                    */
/*                                                                              */
/********************************************************************************/

private final class FrothFileHandler implements BudaFileHandler {
   
   @Override public void handleSaveRequest() {
      froth_repo.saveAll();
    }
   
   @Override public void handleCommitRequest() {
      froth_repo.saveAll();
    }
   
}       // end of inner class FrothFileHanlder
 


/********************************************************************************/
/*                                                                              */
/*      Message handlers                                                        */
/*                                                                              */
/********************************************************************************/

private final class FoamReplyHandler implements MintHandler {
   
   @Override public void receive(MintMessage msg,MintArguments args) {
      msg.replyTo();
    }
    
}       // end of inner class FoamReply



private final class FoamMessageHandler implements MintHandler {
   
   @Override public void receive(MintMessage msg,MintArguments args) {
      String cmd = args.getArgument(0);
      BoardLog.logD("FROTH","Received from FOAM: " + msg.getText());
      Element xml = msg.getXml();
      IvyXmlWriter xw = new IvyXmlWriter();
      switch (cmd) {
         case "UPDATED" :
            String file = IvyXml.getAttrString(xml,"FILE");
            String type = IvyXml.getAttrString(xml,"TYPE");
            String base = IvyXml.getAttrString(xml,"BASE");
            BoardLog.logD("FROTH","Handle update " + file + " " +
                  type + " " + base);
            sync_manager.clearStatus();
            BassFactory.reloadRepository(froth_repo);
   //       froth_repo.reloadRepository();
            break;
         default :
            BoardLog.logE("FROTH","Unknown command from FOAM: " + cmd);
            break;
       }
      
      String rply = xw.toString();
      xw.close();
      if (rply.isBlank()) {
         msg.replyTo();
       }
      else {
         msg.replyTo(rply);
       }
    }

}       // end of inner class FoamReply




}       // end of class FrothFactory




/* end of FrothFactory.java */

