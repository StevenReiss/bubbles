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

import javax.swing.JPopupMenu;

import edu.brown.cs.bubbles.bass.BassConstants;
import edu.brown.cs.bubbles.bass.BassName;
import edu.brown.cs.bubbles.bass.BassNameBase;
import edu.brown.cs.bubbles.bass.BassConstants.BassUpdatableRepository;
import edu.brown.cs.bubbles.buda.BudaBubble;
import edu.brown.cs.bubbles.bass.BassConstants.BassPopupHandler;

class FrothRepository implements FrothConstants, BassConstants, BassUpdatableRepository, BassPopupHandler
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

FrothRepository()
{
   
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




@Override public Iterable<BassName> getAllNames()
{
   return new ArrayList<>();
}


@Override public boolean isEmpty()
{
   return true;
}



@Override public boolean includesRepository(BassRepository br)  
{ 
   return br == this; 
}



@Override public void reloadRepository()
{
}



/********************************************************************************/
/*                                                                              */
/*      Name for replository item                                               */
/*                                                                              */
/********************************************************************************/

private static class FrothName extends BassNameBase {
   
   FrothName() {
    }
   
   @Override public String getProject()                 { return null; }
   @Override public String getSymbolName()              { return null; }
   @Override public String getParameters()              { return null; }
   @Override public String getKey()                     { return null; }
   @Override public BassNameType getNameType()          { return null; }
   @Override public int getModifiers()                  { return BASS_MODIFIERS_UNDEFINED; }
   @Override public int getSortPriority()               { return BASS_DEFAULT_SORT_PRIORITY; }
   
   @Override public BudaBubble createBubble()           { return null; }
   
}


}       // end of class FrothRepository




/* end of FrothRepository.java */

