<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
        <xsl:import href="../calendarscript.xsl"/>
	<xsl:output method="html" encoding="UTF-8"/>

    <xsl:template match="/">
        <html>
        <head>
        <title><xsl:value-of select="/transactionheaders/transactionsetup/relativerecord/worldrecord/name"/></title>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1"/>
        <script language="JavaScript" type="text/JavaScript">
            <xsl:call-template name="calendarscript"/>
            
            function showAll(){
                var link="transactionread?id=<xsl:value-of select="/transactionheaders/transactionsetup/relativerecord/id"/>&amp;trxnumber=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/>";
                document.location=link;
            }
            
            function presetDates(){
                <xsl:call-template name="presetdate">
                    <xsl:with-param name="date" select="/transactionheaders/lastparameters/fromdate"/>
                    <xsl:with-param name="form" select="'fromdateform'"/>
                </xsl:call-template>
                <xsl:call-template name="presetdate">
                    <xsl:with-param name="date" select="/transactionheaders/lastparameters/todate"/>
                    <xsl:with-param name="form" select="'todateform'"/>
                </xsl:call-template>
            }
            
            function searchByDate(){
                var link="transactionread?id=<xsl:value-of select="/transactionheaders/transactionsetup/relativerecord/id"/>&amp;trxnumber=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/>";
                var fromDate="&amp;fromdate=1000-01-01";
                var toDate="&amp;todate=2010-01-01";
                
                if (document.fromdateform.usedate.checked== true){
                    fromDate="&amp;fromdate="+getDate(document.fromdateform);
                    
                }
                if (document.todateform.usedate.checked== true){
                    toDate="&amp;todate="+getDate(document.todateform);
                }

                link=link+fromDate+toDate;
                document.location=link;
            }
            
        </script>

        <link href="assets/style02.css" rel="stylesheet" type="text/css"/>
        </head>

        <body bgcolor="#333333" leftmargin="0" topmargin="0" marginwidth="0" marginheight="0" onload="presetDates();">
        <table width="750" height="100%" border="0" align="center" cellpadding="0" cellspacing="0">
          <tr> 
            <td width="10" rowspan="2" bgcolor="#999900"><xsl:text> </xsl:text></td>
            <td height="60" valign="middle" bgcolor="#333333"><table width="100%" border="0" align="center" cellpadding="0" cellspacing="0">
                <tr> 
                  <td width="15"><strong><font color="#FFFFFF" size="3"></font></strong></td>
                  <td height="35"><strong><font color="#FFFFFF" size="3">STEPS - GAMMA TEST 
                    VERSION (I) </font></strong></td>
                  <td width="120"><xsl:text> </xsl:text></td>
                </tr>
              </table> 
              <table width="724" align="center">
                <tr bgcolor="#666666"> 
                  <td width="110"> <div align="center"><strong><a href="01.htm" class="highlightLink">Customer</a></strong></div></td>
                  <td width="100"> <div align="center"><strong><a href="03.htm" class="highlightLink">Order</a></strong></div></td>
                  <td width="100"> <div align="center"><strong><a href="10.htm" class="highlightLink">Catalog</a></strong></div></td>
                  <td width="100"> <div align="center"><strong><a href="05.htm" class="highlightLink">Inventory</a></strong></div></td>
                  <td width="100"> <div align="center"><strong><a href="06.htm" class="highlightLink">P.O.</a></strong></div></td>
                  <td width="100"> <div align="center"><strong><a href="09.htm" class="highlightLink">Report</a></strong></div></td>
                  <td width="114"> <div align="center"><strong><a href="00.htm" class="highlightLink">Control Panel</a></strong></div></td>
                </tr>
              </table></td>
            <td width="10" rowspan="2" bgcolor="#999900"><img src="../SDRTA/images/spacer.gif" width="1" height="1"/></td>
          </tr>
          <tr> 
            <td valign="top"> <table width="100%" height="100%" border="0" cellpadding="0" cellspacing="0">
                <tr> 
                  <td valign="top">
                    <table width="100%" height="100%" border="0" cellpadding="0" cellspacing="0">
                      <tr bgcolor="#990000"> 
                        <td height="22" bgcolor="#666666"> 
                          <table width="100%" border="0" cellspacing="0" cellpadding="0">
                            <tr> 
                              <td width="15"><xsl:text> </xsl:text></td>
                              <td><strong><font color="#FFFFFF" size="2">#06 - Purchase Order </font></strong></td>
                              <td width="200"><div align="right"><strong><font color="#FFFFFF">
                              <xsl:element name="a">
                                    <xsl:attribute name="href">transactionheadercreate?typeid=<xsl:value-of select="/transactionheaders/transactionsetup/relativerecord/id"/>
                                    </xsl:attribute>
                                    New Order
                                </xsl:element>
                              </font></strong></div></td>
                              <td width="15"> <div align="right"></div></td>
                            </tr>
                          </table>
                          <strong><font color="#FFFFFF"></font></strong> 
                          <div align="right"> 
                          </div></td>
                      </tr>
                      <tr> 
                        <td valign="top" bgcolor="#FFFFFF"> 
                          <div align="center">
                            <font color="#FFFFFF" size="2">
                                <br></br>
                                <table width="700" border="0" cellspacing="0" cellpadding="0">
                                    <tr bgcolor="#666666">
                                        <td>From</td>
                                        <td>To</td>
                                        <td> </td>
                                    </tr>
                                    <tr>
                                        <xsl:call-template name="calendarhtml">
                                            <xsl:with-param name="formname" select="'fromdateform'"/>
                                            <xsl:with-param name="addcheckbox" select="'true'"/>
                                        </xsl:call-template>
                                        
                                        <xsl:call-template name="calendarhtml">
                                            <xsl:with-param name="formname" select="'todateform'"/>
                                            <xsl:with-param name="addcheckbox" select="'true'"/>
                                        </xsl:call-template>
                                        <td>
                                            <input type="button" value="Date" onclick="searchByDate();"/>
                                            <input type="button" value="All" onclick="showAll();"/>
                                        </td>
                                    </tr>
                                </table>
                                <br></br>
                            </font> 
                            <table width="700" border="0" cellspacing="0" cellpadding="0">
                              <tr> 
                                <td width="700">
                                  <table width="100%" border="1" cellspacing="0" cellpadding="0">
                                    <tr bgcolor="#666666"> 
                                      <td> <div align="center"><strong><font color="#FFFFFF">ID</font></strong></div></td>
                                      <td> <div align="center"><strong><font color="#FFFFFF">Date</font></strong></div></td>
                                      <td> <div align="center"><strong><font color="#FFFFFF">From</font></strong></div></td>
                                      <td> <div align="center"><strong><font color="#FFFFFF">To</font></strong></div></td>
                                      <td> <div align="center"><strong><font color="#FFFFFF">Total</font></strong></div></td>
                                      <td> <div align="center"><strong><font color="#FFFFFF">Status</font></strong></div></td>
                                    </tr>
                                    <xsl:for-each select="/transactionheaders/transactionsetup/transactionheader">
                                        <tr>
                                            <td><a href="transactionheaderread?id={id}&amp;trxnumber={trxnumber}"><xsl:value-of select="id"/></a></td>
                                            <td><xsl:value-of select="date"/></td>
                                            <td><a href="relativeview?id={source/relativerecord/id}"><xsl:value-of select="source/relativerecord/worldrecord/name"/></a></td>
                                            <td><a href="relativeview?id={destination/relativerecord/id}"><xsl:value-of select="destination/relativerecord/worldrecord/name"/></a></td>
                                            <td>$<xsl:value-of select="amount"/></td>
                                            <td>
                                                <xsl:if test="status = '0'">
                                                    Open
                                                </xsl:if>
                                                <xsl:if test="status = '1'">
                                                    Transfered
                                                </xsl:if>
                                            </td>
                                        </tr>
                                    </xsl:for-each>
                                  </table>
                                </td>
                              </tr>
                            </table>
                            </div></td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table></td>
          </tr>
        </table>
        </body>
        </html>
    </xsl:template>
</xsl:stylesheet>