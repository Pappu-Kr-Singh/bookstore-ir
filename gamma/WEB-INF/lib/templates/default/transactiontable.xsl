<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/transactionheaders/transactionsetup/relativerecord/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <table>
                    <tr>
                        <td>Note</td>
                        <td>Date</td>
                        <td>From</td>
                        <td>To</td>
                        <td>Total</td>
                    </tr>
                    <xsl:for-each select="/transactionheaders/transactionsetup/transactionheader">
                        <tr>
                            <td><a href="transactionheaderread?id={id}&amp;trxnumber={trxnumber}"><xsl:value-of select="notes"/></a></td>
                            <td><xsl:value-of select="date"/></td>
                            <td><a href="relativeview?id={source/relativerecord/id}"><xsl:value-of select="source/relativerecord/worldrecord/name"/></a></td>
                            <td><a href="relativeview?id={destination/relativerecord/id}"><xsl:value-of select="destination/relativerecord/worldrecord/name"/></a></td>
                            <td>$<xsl:value-of select="amount"/></td>
                        </tr>
                    </xsl:for-each>
                </table>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
