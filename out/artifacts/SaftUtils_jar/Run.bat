set src=./saft.xml
set categories=./categories.csv
set outpath=./
set outname=saftconvertido
set append=familias


java -jar SaftUtils.jar %src% %categories% -o %outpath% -n %outname% -a %append%
