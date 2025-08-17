<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottomgamma.xsl"/>
    <xsl:include href="../leftgamma.xsl"/>
    <xsl:include href="../topgamma.xsl"/>
    <xsl:include href="../attributetablesviewgamma.xsl"/>
    <xsl:include href="../addressgamma.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "styles.css";</style>
                <title>
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>

                <div class="content">
                    <xsl:call-template name="leftmargin">
                    <xsl:with-param name="output-information" select="/relatives/output-information"/>
                    </xsl:call-template>

                    <div class="maincontent">
                        <table class="blocktitle">
                            <tr>
                                <td>
                                    <h2>
                                        <xsl:value-of select="/relatives/relativerecord/worldrecord/name"/>
                                        <xsl:text> </xsl:text>
                                        <xsl:value-of select="/relatives/relativerecord/worldrecord/description"/>
                                    </h2>
                                </td>
                                <td class="blocktitleoptions">
                                    <xsl:element name="a">
                                        <xsl:attribute name="href">relativewrite?id=<xsl:value-of select="/relatives/relativerecord/id"/>
                                        </xsl:attribute>
                                        <img src="images/edit.gif" alt="Edit"/>
                                    </xsl:element>
                                    <xsl:element name="a">
                                        <xsl:attribute name="href">relativeview?id=<xsl:value-of select="/relatives/relativerecord/id"/>&amp;xml=true
                                        </xsl:attribute>
                                        <img src="images/xml.gif" alt="XML View"/>
                                    </xsl:element>
                                </td>
                            </tr>
                        </table>
                        
                        
                        
                        <div style="postion: relative; width: 601px; height: 450px; left: 0px; top 0px;">
                            <div style="position: absolute; width: 601px; height: 258px; z-index: 1; left: 9px; top: 43px; background-color: #C0C0C0" id="layer1">
                                <div style="position: absolute; width: 101px; height: 258px; z-index: 1; left: 603px; top: 0px; background-color: #C0C0C0" id="layer2">
                                        <p></p>
                                        <table border="1" width="97%" id="table9">
                                                <tr>
                                                        <td class="formfield" width="55">Emply #></td>
                                                        <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/EMPNO"/></td>
                                                </tr>
                                                <tr>
                                                        <td class="formfield" width="55">Sex></td>
                                                        <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/Gender"/></td>
                                                </tr>
                                                <tr>
                                                        <td class="formfield" width="55">Mar Sts></td>
                                                        <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/MaritalStatus"/></td>
                                                </tr>
                                                <tr>
                                                        <td class="formfield" width="55">Ethnic></td>
                                                        <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/ETHNICCOD"/></td>
                                                </tr>
                                                <tr>
                                                        <td class="formfield" width="55">Join></td>
                                                        <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/Join"/></td>
                                                </tr>
                                        </table>
                                </div>
                                <table border="1" width="100%" id="table2">
                                        <tr>
                                                <td width="71" class="formfield">Name></td>
                                                <td bgcolor="#FFFFFF" width="154"><xsl:value-of select="/relatives/relativerecord/worldrecord/name"/></td>
                                                <td bgcolor="#FFFFFF" width="164"></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/worldrecord/description"/></td>
                                                <td bgcolor="#FFFFFF" width="41"></td>
                                        </tr>
                                        <tr>
                                                <td width="71" class="formfield">Legal Name></td>
                                                <td bgcolor="#FFFFFF" width="154"></td>
                                                <td bgcolor="#FFFFFF" width="164"></td>
                                                <td bgcolor="#FFFFFF"></td>
                                                <td bgcolor="#FFFFFF" width="41"></td>
                                        </tr>
                                </table>
                                <table border="1" width="77%" id="table3">
                                        <tr>
                                                <td width="72" class="formfield">Care of></td>
                                                <td bgcolor="#FFFFFF"></td>
                                                <td bgcolor="#FFFFFF" width="110"></td>
                                        </tr>
                                        <tr>
                                                <td width="72" class="formfield">Address></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/worldrecord/address/building"/><xsl:text> </xsl:text><xsl:value-of select="/relatives/relativerecord/worldrecord/address/street"/></td>
                                                <td bgcolor="#FFFFFF" width="110"></td>
                                        </tr>
                                        <tr>
                                                <td width="72" class="formfield"></td>
                                                <td bgcolor="#FFFFFF"></td>
                                                <td bgcolor="#FFFFFF" width="110"></td>
                                        </tr>
                                </table>
                                <table border="1" width="100%" id="table4">
                                        <tr>
                                                <td width="72" class="formfield">City></td>
                                                <td width="157" bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/worldrecord/address/city"/></td>
                                                <td width="96"></td>
                                                <td width="125">Last Adr Change></td>
                                                <td bgcolor="#FFFFFF"></td>
                                        </tr>
                                </table>
                                <table border="1" width="39%" id="table5">
                                        <tr>
                                                <td width="73" class="formfield">St/Zip/Cntry></td>
                                                <td bgcolor="#FFFFFF" width="22"><xsl:value-of select="/relatives/relativerecord/worldrecord/address/state"/></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/worldrecord/address/zip"/></td>
                                                <td bgcolor="#FFFFFF" width="29"><xsl:value-of select="/relatives/relativerecord/worldrecord/address/country"/></td>
                                        </tr>
                                </table>
                                <table border="1" width="63%" id="table6">
                                        <tr>
                                                <td width="72" class="formfield">Corp Name></td>
                                                <td bgcolor="#FFFFFF"></td>
                                        </tr>
                                </table>
                                <table border="1" width="86%" id="table7">
                                        <tr>
                                                <td width="72" class="formfield">Home Phone></td>
                                                <td width="84" bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/TelephoneHome"/></td>
                                                <td width="90"></td>
                                                <td width="82" class="formfield">Service></td>
                                                <td bgcolor="#FFFFFF"></td>
                                        </tr>
                                </table>
                                <table border="1" width="86%" id="table8">
                                        <tr>
                                                <td width="72" class="formfield">E-Mail></td>
                                                <td bgcolor="#FFFFFF"><a href="mailto:{/relatives/relativerecord/relationshipattributes/Email}"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/Email"/></a></td>
                                        </tr>
                                </table>
                            </div>
                            <div style="position: absolute; width: 222px; height: 151px; z-index: 2; left: 9px; top: 303px; background-color: #C0C0C0" id="layer3">
                                <table border="1" width="96%" id="table10">
                                        <tr>
                                                <td class="formfield" width="70">Citizen Code></td>
                                                <td width="18" bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/CITIZENCOD"/></td>
                                                <td></td>
                                        </tr>
                                </table>
                                <table border="1" width="75%" id="table11">
                                        <tr>
                                                <td class="formfield" width="71">Expire></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/CITIZEXP"/></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="71">Appl Date></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/APPDAT"/></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="71">Birth Date></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/BIRTHDAT"/></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="71">Death Date></td>
                                                <td bgcolor="#FFFFFF"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/DEATHDAT"/></td>
                                        </tr>
                                </table>
                            </div>
                            <div style="position: absolute; width: 479px; height: 151px; z-index: 3; left: 234px; top: 303px; background-color: #C0C0C0" id="layer4">
                                <table border="1" width="94%" id="table12">
                                        <tr>
                                                <td class="formfield" width="109">IFee Chg></td>
                                                <td width="75"><xsl:value-of select="/relatives/relativerecord/relationshipattributes/IFEECHG"/></td>
                                                <td class="formfield" width="144">Earnings Ytd><xsl:value-of select="/relatives/relativerecord/relationshipattributes/EARNINGS"/></td>
                                                <td></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="109">IFee Paid></td>
                                                <td width="75"></td>
                                                <td class="formfield" width="144">Prior Yr Ern></td>
                                                <td><xsl:value-of select="/relatives/relativerecord/relationshipattributes/PRIYREARN"/></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="109">RFee Chg></td>
                                                <td width="75"></td>
                                                <td class="formfield" width="144">Wrk Dues Amt></td>
                                                <td></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="109">Dues></td>
                                                <td width="75"></td>
                                                <td class="formfield" width="144">Paid To></td>
                                                <td><xsl:value-of select="/relatives/relativerecord/relationshipattributes/PAIDTODAT"/></td>
                                        </tr>
                                </table>
                                <table border="1" width="42%" id="table13">
                                        <tr>
                                                <td class="formfield" width="108">Assess></td>
                                                <td></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="108">Overpay></td>
                                                <td><xsl:value-of select="/relatives/relativerecord/relationshipattributes/OVERPAY"/></td>
                                        </tr>
                                        <tr>
                                                <td class="formfield" width="108">Balance></td>
                                                <td></td>
                                        </tr>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
<!-- Stylus Studio meta-information - (c) 2004-2005. Progress Software Corporation. All rights reserved.
<metaInformation>
<scenarios/><MapperMetaTag><MapperInfo srcSchemaPathIsRelative="yes" srcSchemaInterpretAsXML="no" destSchemaPath="" destSchemaRoot="" destSchemaPathIsRelative="yes" destSchemaInterpretAsXML="no"/><MapperBlockPosition></MapperBlockPosition></MapperMetaTag>
</metaInformation>
-->