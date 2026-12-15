/********************************************************************************/
/*                                                                              */
/*              FrothDocument.java                                              */
/*                                                                              */
/*      Our extension of RSyntaxDocument                                        */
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

import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.TokenMakerFactory;
import org.fife.ui.rtextarea.RDocumentContent;

class FrothDocument extends RSyntaxDocument implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothDocument(String style)
{
   super(style);
}


FrothDocument(TokenMakerFactory tmf,String style)
{
   super(tmf,style);
}


FrothDocument(TokenMakerFactory tmf,String style,RDocumentContent cnt)
{
   super(tmf,style,cnt);
}


/********************************************************************************/
/*                                                                              */
/*      Overrides                                                               */
/*                                                                              */
/********************************************************************************/

RDocumentContent getRContent()
{
   return (RDocumentContent) getContent();
}


}       // end of class FrothDocument




/* end of FrothDocument.java */

